$KAFKA_HOME = "C:\Users\akshaymh\Softwares\kafka-3.7.0"
$JAVA_HOME = "C:\Program Files (x86)\Java\jdk-25.0.2"
$javaExe = "$JAVA_HOME\bin\java.exe"

# Build classpath
$libs = Get-ChildItem "$KAFKA_HOME\libs\*.jar" | ForEach-Object { $_.FullName }
$classpath = ($libs -join ";")

$topic = $args[0]
$partitions = $args[1]
$replication = $args[2]
$bootstrap = "localhost:9092"

if ($args[0] -eq "--list") {
    & $javaExe -cp $classpath org.apache.kafka.tools.TopicCommand --list --bootstrap-server $bootstrap
} else {
    & $javaExe -cp $classpath org.apache.kafka.tools.TopicCommand --create --topic $topic --bootstrap-server $bootstrap --partitions $partitions --replication-factor $replication --if-not-exists
}
