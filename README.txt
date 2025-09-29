Spostarsi tramite terminale nella root del progetto, usare i seguenti comandi per:
Compilare codice:  javac -d bin -cp gson-2.11.0.jar src/client_package_CROSS/*.java src/server_package_CROSS/*.java src/shared_utils_CROSS/*.java
Creare Client.jar:  jar cvfm client.jar manifests/client_manifest.mf -C bin client_package_CROSS -C bin shared_utils_CROSS
Creare Server.jar:  jar cvfm server.jar manifests/server_manifest.mf -C bin server_package_CROSS -C bin shared_utils_CROSS
Eseguire server.jar:  java -cp gson-2.11.0.jar:server.jar server_package_CROSS.ServerMain
Eseguire client.jar:  java -cp gson-2.11.0.jar:client.jar client_package_CROSS.ClientMain

!! parametri di input (porte, IP..) configurati direttamente da programma !!