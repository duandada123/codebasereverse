param(
    [string]$SourcePath = 'E:\work\gxzd\invoiceservices',
    [string]$OutputPath = 'E:\ai-work\codebase-reverse\docs\invoiceservices\inventory'
)

$ErrorActionPreference = 'Stop'
$sourceRoot = (Resolve-Path -LiteralPath $SourcePath).Path.TrimEnd('\')
$null = New-Item -ItemType Directory -Path $OutputPath -Force
$assets = [System.Collections.Generic.List[object]]::new()
$endpoints = [System.Collections.Generic.List[object]]::new()
$tables = [System.Collections.Generic.List[object]]::new()
$fields = [System.Collections.Generic.List[object]]::new()
$triggers = [System.Collections.Generic.List[object]]::new()
$dependencies = [System.Collections.Generic.List[object]]::new()
$configKeys = [System.Collections.Generic.List[object]]::new()
$sqlTables = [System.Collections.Generic.List[object]]::new()
$moduleRows = [System.Collections.Generic.List[object]]::new()

function Get-LineNumber([string]$Text, [int]$Index) {
    return 1 + ([regex]::Matches($Text.Substring(0, $Index), "`n")).Count
}

function Get-MappingPaths([string]$Arguments) {
    $pathExpression = [regex]::Match($Arguments, '(?:value|path)\s*=\s*(\{[^}]*\}|"[^"]*")')
    if ($pathExpression.Success) { $value = $pathExpression.Groups[1].Value }
    elseif ($Arguments -match '^\s*(?:\{|\")') { $value = ($Arguments -split ',\s*(?:method|consumes|produces|headers|params)\s*=')[0] }
    else { return ,@('') }
    $values = @([regex]::Matches($value, '"([^"\r\n]*)"') | ForEach-Object { $_.Groups[1].Value })
    if ($values.Count -eq 0) { return ,@('') }
    return ,$values
}

foreach ($moduleDir in Get-ChildItem -LiteralPath $sourceRoot -Directory | Where-Object { $_.Name -ne '.idea' } | Sort-Object Name) {
    $module = $moduleDir.Name
    $pomPath = Join-Path $moduleDir.FullName 'pom.xml'
    $parent = ''
    if (Test-Path -LiteralPath $pomPath) {
        $pom = [xml](Get-Content -Raw -LiteralPath $pomPath)
        $parent = "$($pom.project.parent.groupId):$($pom.project.parent.artifactId):$($pom.project.parent.version)"
        foreach ($dep in $pom.project.dependencies.dependency) {
            $dependencies.Add([pscustomobject]@{Module=$module; GroupId=[string]$dep.groupId; ArtifactId=[string]$dep.artifactId; Version=[string]$dep.version; Scope=[string]$dep.scope})
        }
    }
    $javaFiles = @(Get-ChildItem -LiteralPath $moduleDir.FullName -File -Recurse -Filter '*.java' | Sort-Object FullName)
    $moduleRows.Add([pscustomobject]@{Module=$module; JavaFiles=$javaFiles.Count; MainJava=@($javaFiles | Where-Object {$_.FullName -match '\\src\\main\\java\\'}).Count; TestJava=@($javaFiles | Where-Object {$_.FullName -match '\\src\\test\\java\\'}).Count; Parent=$parent})
    foreach ($file in $javaFiles) {
        $relative = $file.FullName.Substring($sourceRoot.Length + 1).Replace('\','/')
        $raw = Get-Content -Raw -LiteralPath $file.FullName
        if ($null -eq $raw) { $raw = '' }
        # Preserve line numbers while excluding comments from syntax discovery.
        $clean = [regex]::Replace($raw, '(?s)/\*.*?\*/|(?m)^\s*//[^\r\n]*', {param($match) [regex]::Replace($match.Value, '[^\r\n]', ' ')})
        $typeMatch = [regex]::Match($clean, '\b(?:class|interface|enum)\s+(\w+)')
        $symbol = if($typeMatch.Success){$typeMatch.Groups[1].Value}else{$file.BaseName}
        $kind = switch -Regex ($relative) {
            '/src/test/' {'测试'; break}
            '/dto/' {'DTO'; break}
            '/vo/' {'VO'; break}
            '/query/' {'查询对象'; break}
            '/updater/' {'更新对象'; break}
            '/mapper/' {'映射器'; break}
            '/repository/|Repository\.java$' {'仓储或DAO'; break}
            '/controller/|/hsfapi/' {'HTTP入口'; break}
            '/hsf/' {'远程接口实现'; break}
            '/event/' {'事件或处理器'; break}
            '/jobs?/|/kafka/|/listener/|/mq/' {'任务或消息'; break}
            '/config/' {'配置'; break}
            default {if($clean -match '@Entity\b'){'持久化实体'}elseif($clean -match '\benum\s'){'枚举'}elseif($clean -match '\binterface\s'){'接口'}else{'类'}}
        }
        $assets.Add([pscustomobject]@{Module=$module; File=$relative; Symbol=$symbol; Kind=$kind; Lines=1+([regex]::Matches($raw,"`n")).Count; SourceSha256=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash})
        $tableMatch = [regex]::Match($clean, '@Table\s*\(\s*name\s*=\s*"([^"]+)"')
        if ($tableMatch.Success) {
            $table = $tableMatch.Groups[1].Value
            $tables.Add([pscustomobject]@{Module=$module; Table=$table; Entity=$symbol; File=$relative; Line=(Get-LineNumber $raw $tableMatch.Index); Evidence='源码注解；物理DDL未核验'})
            foreach ($fm in [regex]::Matches($clean, '(?m)^\s*(?:private|protected|public)\s+(?!static\b)(?:final\s+)?([\w.<>?, \[\]]+?)\s+(\w+)\s*(?:=[^;]*)?;')) {
                $fields.Add([pscustomobject]@{Module=$module; Table=$table; Entity=$symbol; JavaField=$fm.Groups[2].Value; JavaType=$fm.Groups[1].Value.Trim(); PhysicalColumn='unknown'; SqlType='unknown'; Constraints='unknown'; File=$relative; Line=(Get-LineNumber $raw $fm.Index)})
            }
        }
        foreach ($sm in [regex]::Matches($clean, '(?i)\b(from|join|insert\s+into|update|delete\s+from)\s+`?([A-Za-z_][A-Za-z0-9_.]*)`?')) {
            if ($sm.Groups[2].Value -notmatch '^(this|new|the|null|set|a|by|is|order|String|JSON)$') {
                $sqlTables.Add([pscustomobject]@{Module=$module; Operation=$sm.Groups[1].Value.ToLowerInvariant(); Candidate=$sm.Groups[2].Value; File=$relative; Line=(Get-LineNumber $raw $sm.Index); Evidence='SQL或JPQL文本候选；需人工区分表、实体、动态表名和非SQL文本'})
            }
        }
        if ($clean -match '@(?:RestController|Controller)\b') {
            $classIndex = [regex]::Match($clean,'\bclass\s').Index
            $prefix = $clean.Substring(0,$classIndex)
            $baseMatch = [regex]::Match($prefix,'@RequestMapping\s*\(([^)]*)\)')
            $basePaths = if($baseMatch.Success){Get-MappingPaths $baseMatch.Groups[1].Value}else{@('')}
            $mappingMatches = [regex]::Matches($clean, '@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping)\s*(?:\(([^)]*)\))?')
            foreach ($mm in $mappingMatches) {
                if($mm.Index -lt $classIndex){continue}
                $suffix = $clean.Substring($mm.Index+$mm.Length)
                $method = [regex]::Match($suffix, '(?s)\bpublic\s+(?:(?:final|static)\s+)*(.+?)\s+(\w+)\s*\(')
                if(!$method.Success){continue}
                $verb = $mm.Groups[1].Value.Replace('Mapping','').ToUpperInvariant()
                if($verb -eq 'REQUEST'){
                    $verbs = @([regex]::Matches($mm.Groups[2].Value,'RequestMethod\.(\w+)') | ForEach-Object {$_.Groups[1].Value})
                    $verb = if($verbs.Count){$verbs -join ','}else{'ANY'}
                }
                foreach($base in $basePaths){foreach($route in (Get-MappingPaths $mm.Groups[2].Value)){
                    $path = '/' + ((@($base.Trim('/'),$route.Trim('/')) | Where-Object {$_ -ne ''}) -join '/')
                    $path = [regex]::Replace($path,'/+','/')
                    $endpoints.Add([pscustomobject]@{Module=$module; Verb=$verb; Path=$path; Class=$symbol; Method=$method.Groups[2].Value; ReturnType=($method.Groups[1].Value -replace '\s+',' ').Trim(); File=$relative; Line=(Get-LineNumber $raw $mm.Index); Evidence='Controller声明；未拼接运行时网关前缀，未补全外部接口继承映射'})
                }}
            }
        }
        foreach($tm in [regex]::Matches($clean,'@(EventListener|TransactionalEventListener|Subscribe|StreamListener|Scheduled|PostConstruct)\b(?:\s*\([^)]*\))?')){
            $next = [regex]::Match($clean.Substring($tm.Index+$tm.Length),'(?s)\b(?:public|protected|private)\s+(?:(?:final|static)\s+)*[^;{}]+?\s+(\w+)\s*\(([^)]*)\)')
            $triggers.Add([pscustomobject]@{Module=$module; Trigger=$tm.Groups[1].Value; Class=$symbol; Method=if($next.Success){$next.Groups[1].Value}else{'unknown'}; Parameter=if($next.Success){($next.Groups[2].Value -replace '\s+',' ').Trim()}else{'unknown'}; File=$relative; Line=(Get-LineNumber $raw $tm.Index)})
        }
        if($clean -match '\bimplements\s+[^\{]*(?:SimpleJob|CommandLineRunner|MessageListener)\b'){
            $triggers.Add([pscustomobject]@{Module=$module; Trigger='SimpleJob/CommandLineRunner/MessageListener'; Class=$symbol; Method='execute/run/consume（见源码）'; Parameter='见源码'; File=$relative; Line=(Get-LineNumber $raw $typeMatch.Index)})
        }
        foreach($cm in [regex]::Matches($clean, '@Value\s*\(\s*"\$\{([^}:]+)(?::[^}]*)?\}"\s*\)')){
            $configKeys.Add([pscustomobject]@{Module=$module; Key=$cm.Groups[1].Value; File=$relative; Line=(Get-LineNumber $raw $cm.Index)})
        }
    }
}

$exports = [ordered]@{
    'modules.csv'=$moduleRows; 'source-assets.csv'=$assets; 'http-endpoints.csv'=$endpoints;
    'entity-tables.csv'=$tables; 'entity-fields.csv'=$fields; 'automatic-triggers.csv'=$triggers;
    'dependencies.csv'=$dependencies; 'configuration-keys.csv'=$configKeys; 'sql-table-candidates.csv'=$sqlTables
}
foreach($name in $exports.Keys){$exports[$name] | Export-Csv -LiteralPath (Join-Path $OutputPath $name) -NoTypeInformation -Encoding utf8BOM}
$summary = [ordered]@{SourcePath=$sourceRoot; GeneratedAt=(Get-Date -Format o); Modules=$moduleRows.Count; JavaFiles=$assets.Count; ControllerEndpoints=$endpoints.Count; EntityMappings=$tables.Count; DeclaredEntityFields=$fields.Count; AutomaticTriggers=$triggers.Count; Limitations=@('静态正则索引，不代表编译、运行或逐功能语义验证','字段仅列实体本类声明；继承字段及物理列类型/约束待补证','SQL候选包含JPQL及动态SQL片段，不等同于已确认物理表','仅索引源码@Value键，不复制任何配置值')}
$summary | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath (Join-Path $OutputPath 'summary.json') -Encoding utf8

# Render navigable Markdown as generated analysis artifacts, not source edits.
$httpDoc = [System.Collections.Generic.List[string]]::new()
$httpDoc.Add('# HTTP 接口索引')
$httpDoc.Add('')
$httpDoc.Add('仅登记本地 Controller 的声明。未解析外部接口继承的映射、动态网关路径、服务前缀、鉴权链或运行时 Bean。ANY 表示未限制 HTTP 方法。路径相同但模块不同的条目不能视为同一部署入口。')
foreach($group in $endpoints | Group-Object Module){
    $httpDoc.Add(''); $httpDoc.Add("## $($group.Name)（$($group.Count) 条）"); $httpDoc.Add('')
    $httpDoc.Add('| HTTP | 服务内路径 | 类与方法 | 证据 |'); $httpDoc.Add('| --- | --- | --- | --- |')
    foreach($row in $group.Group){
        $target = ($sourceRoot.Replace('\','/') + '/' + $row.File + ':' + $row.Line)
        $httpDoc.Add("| $($row.Verb) | ``$($row.Path)`` | ``$($row.Class).$($row.Method)`` | [源码](<$target>) |")
    }
}
$httpDoc | Set-Content -LiteralPath (Join-Path $OutputPath 'http-endpoints.md') -Encoding utf8

$fieldDoc = [System.Collections.Generic.List[string]]::new()
$fieldDoc.Add('# 实体表与声明字段索引'); $fieldDoc.Add('')
$fieldDoc.Add('本文件仅反映显式 @Table 映射及实体本类字段。Java 字段不等于已确认物理列；命名策略、DDL、继承字段、SQL 类型、精度、长度、默认值、外键与索引均须另外核验。下表中这些未核验属性统一为 unknown。没有 @Table 的 JDBC 源对象另见 sql-table-candidates.csv。')
foreach($row in $tables){
    $target = ($sourceRoot.Replace('\','/') + '/' + $row.File + ':' + $row.Line)
    $fieldDoc.Add(''); $fieldDoc.Add("## $($row.Table)"); $fieldDoc.Add('')
    $fieldDoc.Add("模块：``$($row.Module)``；实体：``$($row.Entity)``；[源码](<$target>)。")
    $fieldDoc.Add(''); $fieldDoc.Add('| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |'); $fieldDoc.Add('| --- | --- | --- |')
    foreach($field in $fields | Where-Object {$_.File -eq $row.File}){
        $fieldDoc.Add("| ``$($field.JavaField)`` | ``$($field.JavaType)`` | unknown |")
    }
}
$fieldDoc | Set-Content -LiteralPath (Join-Path $OutputPath 'entity-fields.md') -Encoding utf8
$summary | ConvertTo-Json -Depth 5
