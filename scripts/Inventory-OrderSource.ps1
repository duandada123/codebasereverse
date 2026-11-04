param(
    [string]$SourcePath = 'E:\work\gxzd\orderservices',
    [string]$OutputPath = 'E:\ai-work\codebase-reverse\docs\orderservices\inventory'
)

$ErrorActionPreference = 'Stop'
# Reuse the existing parameterized scanner, leaving invoice output untouched.
& (Join-Path $PSScriptRoot 'Inventory-InvoiceSource.ps1') -SourcePath $SourcePath -OutputPath $OutputPath
$orderRoot = (Resolve-Path -LiteralPath $SourcePath).Path.TrimEnd('\')
$bindings = [System.Collections.Generic.List[object]]::new()
$rpc = [System.Collections.Generic.List[object]]::new()
$mapperStatements = [System.Collections.Generic.List[object]]::new()
$mappedTables = [System.Collections.Generic.List[object]]::new()
$resources = [System.Collections.Generic.List[object]]::new()
$legacyFields = [System.Collections.Generic.List[object]]::new()
$sqlAnnotations = [System.Collections.Generic.List[object]]::new()
$javaAssets = @(Import-Csv -LiteralPath (Join-Path $OutputPath 'source-assets.csv'))
$javaFiles = @(Get-ChildItem -LiteralPath $orderRoot -Recurse -File -Filter '*.java')
$xmlFiles = @(Get-ChildItem -LiteralPath $orderRoot -Recurse -File -Filter '*.xml' | Where-Object {$_.FullName -match '\\src\\main\\resources\\'})

function Get-OrderLine([string]$Text,[int]$Index){ return 1+([regex]::Matches($Text.Substring(0,$Index),"`n")).Count }
function Get-XmlAttributes([string]$Text){
    $attrs=@{}
    foreach($m in [regex]::Matches($Text,'([\w:-]+)\s*=\s*"([^"]*)"')){$attrs[$m.Groups[1].Value]=$m.Groups[2].Value}
    return $attrs
}
foreach($file in $xmlFiles){
    $relative=$file.FullName.Substring($orderRoot.Length+1).Replace('\','/')
    $module=$relative.Split('/')[0]
    $raw=Get-Content -Raw -LiteralPath $file.FullName
    if($null -eq $raw){$raw=''}
    $clean=[regex]::Replace($raw,'(?s)<!--.*?-->',{param($m) [regex]::Replace($m.Value,'[^\r\n]',' ')})
    foreach($m in [regex]::Matches($clean,'<hsf:(provider|consumer)\b([^>]+)>')){
        $a=Get-XmlAttributes $m.Groups[2].Value
        $bindings.Add([pscustomobject]@{Module=$module;Direction=$m.Groups[1].Value;Id=$a['id'];Interface=$a['interface'];BeanRef=$a['ref'];Version=$a['version'];Group=$a['group'];File=$relative;Line=(Get-OrderLine $raw $m.Index)})
    }
    $ns=[regex]::Match($clean,'<mapper\s+namespace="([^"]+)"').Groups[1].Value
    foreach($m in [regex]::Matches($clean,'<(select|insert|update|delete)\b([^>]+)>')){
        $a=Get-XmlAttributes $m.Groups[2].Value
        if($a.ContainsKey('id')){$mapperStatements.Add([pscustomobject]@{Module=$module;Namespace=$ns;Id=$a['id'];Operation=$m.Groups[1].Value;File=$relative;Line=(Get-OrderLine $raw $m.Index)})}
    }
    foreach($m in [regex]::Matches($clean,'(?i)\b(from|join|insert\s+into|update|delete\s+from)\s+`?([A-Za-z_][\w.]*)`?')){
        $mappedTables.Add([pscustomobject]@{Module=$module;Candidate=$m.Groups[2].Value;Operation=$m.Groups[1].Value.ToLowerInvariant();File=$relative;Line=(Get-OrderLine $raw $m.Index);Evidence='Mapper XML SQL文本候选，非DDL'})
    }
}
$providerRefs=@($bindings | Where-Object {$_.Direction -eq 'provider'} | ForEach-Object {$_.BeanRef})
foreach($file in $javaFiles){
    $relative=$file.FullName.Substring($orderRoot.Length+1).Replace('\','/')
    if($relative -match '/src/test/'){continue}
    $raw=Get-Content -Raw -LiteralPath $file.FullName
    if($null -eq $raw){continue}
    $clean=[regex]::Replace($raw,'(?s)/\*.*?\*/|(?m)^\s*//[^\r\n]*',{param($m) [regex]::Replace($m.Value,'[^\r\n]',' ')})
    if($relative -match '/entity/' -and $clean -notmatch '@Table\s*\('){
        foreach($fm in [regex]::Matches($clean,'(?m)^\s*(?:private|protected|public)\s+(?!static\b)(?:final\s+)?([\w.<>?, \[\]]+?)\s+(\w+)\s*(?:=[^;]*)?;')){
            $legacyFields.Add([pscustomobject]@{Module=$relative.Split('/')[0];Class=$file.BaseName;JavaField=$fm.Groups[2].Value;JavaType=$fm.Groups[1].Value.Trim();PhysicalTable='unknown（无显式Table映射）';PhysicalColumn='unknown';File=$relative;Line=(Get-OrderLine $raw $fm.Index)})
        }
    }
    foreach($sm in [regex]::Matches($clean,'@(Select|Insert|Update|Delete)\b\s*\(')){
        $sqlAnnotations.Add([pscustomobject]@{Module=$relative.Split('/')[0];Operation=$sm.Groups[1].Value;File=$relative;Line=(Get-OrderLine $raw $sm.Index);Evidence='Java SQL注解位置；不含完整SQL契约'})
    }
    $cm=[regex]::Match($clean,'\bclass\s+([\w$]+)\s*(?:extends\s+[^\{]+?)?\s+implements\s+([^\{]+)\{')
    if(!$cm.Success){continue}
    $symbol=$cm.Groups[1].Value
    $bean=$symbol.Substring(0,1).ToLowerInvariant()+$symbol.Substring(1)
    $isProvider=$providerRefs -contains $bean
    if(!$isProvider -and $relative -notmatch '/hsf/' -and $symbol -notin @('OrderGatewayServiceImpl','CalculateOrderServiceImpl')){continue}
    foreach($m in [regex]::Matches($clean,'(?m)^\s*public\s+(?:(?:final|static|synchronized)\s+)*([^\r\n{};=]+?)\s+([\w$]+)\s*\(([^)]*)\)')){
        $name=$m.Groups[2].Value
        if($name -match '^(getClass|equals|hashCode|toString|canEqual)$'){continue}
        $rpc.Add([pscustomobject]@{Module=$relative.Split('/')[0];Class=$symbol;Implements=($cm.Groups[2].Value -replace '\s+',' ').Trim();Method=$name;Parameters=($m.Groups[3].Value -replace '\s+',' ').Trim();ReturnType=$m.Groups[1].Value.Trim();ProviderBeanMatch=$isProvider;File=$relative;Line=(Get-OrderLine $raw $m.Index);Evidence='实现类公开方法候选；可能含辅助方法，需与外部interface对齐'})
    }
}
foreach($file in Get-ChildItem -LiteralPath $orderRoot -Recurse -File | Where-Object {$_.Name -eq 'pom.xml' -or $_.FullName -match '\\src\\main\\resources\\'}){
    $resources.Add([pscustomobject]@{File=$file.FullName.Substring($orderRoot.Length+1).Replace('\','/');Bytes=$file.Length;SourceSha256=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash})
}
$exports=[ordered]@{'hsf-bindings.csv'=$bindings;'rpc-method-candidates.csv'=$rpc;'mapper-statements.csv'=$mapperStatements;'mapper-table-candidates.csv'=$mappedTables;'resource-assets.csv'=$resources;'legacy-model-fields.csv'=$legacyFields;'sql-annotations.csv'=$sqlAnnotations}
foreach($name in $exports.Keys){$exports[$name] | Export-Csv -LiteralPath (Join-Path $OutputPath $name) -NoTypeInformation -Encoding utf8BOM}
$doc=[System.Collections.Generic.List[string]]::new()
$doc.Add('# HSF 绑定与实现方法候选');$doc.Add('')
$doc.Add('HSF XML中的provider/consumer是显式配置证据；实现类公开方法仅是候选，可能包含辅助方法，未取得外部interface时不能把每个方法都认定为正式RPC契约。未发现provider XML的工程不等于运行时没有服务，可能存在缺失资源或其他装配。')
$doc.Add('');$doc.Add('## 显式提供者绑定');$doc.Add('')
$doc.Add('| 模块 | 接口 | Bean | 来源 |');$doc.Add('| --- | --- | --- | --- |')
foreach($b in $bindings | Where-Object {$_.Direction -eq 'provider'}){
    $target=$orderRoot.Replace('\','/')+'/'+$b.File+':'+$b.Line
    $doc.Add("| $($b.Module) | ``$($b.Interface)`` | ``$($b.BeanRef)`` | [源码](<$target>) |")
}
foreach($g in $rpc | Group-Object Module){
    $doc.Add('');$doc.Add("## $($g.Name) 的实现方法候选");$doc.Add('')
    $doc.Add('| 实现类 | 方法 | 参数 | 来源 |');$doc.Add('| --- | --- | --- | --- |')
    foreach($m in $g.Group){$target=$orderRoot.Replace('\','/')+'/'+$m.File+':'+$m.Line;$doc.Add("| ``$($m.Class)`` | ``$($m.Method)`` | ``$($m.Parameters)`` | [源码](<$target>) |")}
}
$doc | Set-Content -LiteralPath (Join-Path $OutputPath 'rpc-methods.md') -Encoding utf8
$supplement=[ordered]@{Providers=@($bindings | Where-Object {$_.Direction -eq 'provider'}).Count;Consumers=@($bindings | Where-Object {$_.Direction -eq 'consumer'}).Count;RpcPublicMethodCandidates=$rpc.Count;MapperStatements=$mapperStatements.Count;MapperTableCandidates=$mappedTables.Count;JavaSqlAnnotations=$sqlAnnotations.Count;LegacyModelFiles=@($legacyFields | Select-Object -ExpandProperty File -Unique).Count;LegacyModelDeclaredFields=$legacyFields.Count;ResourceFiles=$resources.Count;DistinctJpaTableNames=@(Import-Csv (Join-Path $OutputPath 'entity-tables.csv') | Select-Object -ExpandProperty Table -Unique).Count}
$supplement | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $OutputPath 'supplement-summary.json') -Encoding utf8
$supplement | ConvertTo-Json
