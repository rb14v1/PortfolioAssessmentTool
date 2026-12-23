param(
    $xsltPath,
    $inputXml,
    $outputXml
    )
$xslt = New-Object System.Xml.Xsl.XslCompiledTransform;
$xslt.load( "$xsltPath" )
$xslt.Transform( "$inputXml", "$outputXml" )