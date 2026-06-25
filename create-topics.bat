@echo off
set KAFKA_HOME=C:\Users\akshaymh\Softwares\kafka-3.7.0
cd /d %KAFKA_HOME%
call bin\windows\kafka-topics.bat --create --topic fusionTopic1 --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1 --if-not-exists
call bin\windows\kafka-topics.bat --create --topic fusionTopic2 --bootstrap-server localhost:9092 --partitions 5 --replication-factor 1 --if-not-exists
call bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
pause
