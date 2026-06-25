$KAFKA_HOME = "C:\Users\akshaymh\Softwares\kafka-3.7.0"
$JAVA_HOME = "C:\Program Files (x86)\Java\jdk-25.0.2"
$env:KAFKA_HOME = $KAFKA_HOME
$env:JAVA_HOME = $JAVA_HOME

# Build classpath with libs folder
$libs = Get-ChildItem "$KAFKA_HOME\libs\*.jar" | ForEach-Object { $_.FullName }
$classpath = ($libs -join ";") + ";$KAFKA_HOME\libs"

Write-Host "Starting Zookeeper..."
Write-Host "KAFKA_HOME: $KAFKA_HOME"
Write-Host "JAVA_HOME: $JAVA_HOME"

$javaExe = "$JAVA_HOME\bin\java.exe"

& $javaExe -Xmx512M -Xms512M -server -cp $classpath "-Dlog4j.configuration=file:$KAFKA_HOME/config/log4j.properties" org.apache.zookeeper.server.quorum.QuorumPeerMain "$KAFKA_HOME/config/zookeeper.properties"
