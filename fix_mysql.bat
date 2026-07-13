@echo off
echo 123456 | ssh -o StrictHostKeyChecking=no root@192.168.200.128 "mysql -uroot -p123456 -e \"GRANT ALL PRIVILEGES ON *.* TO 'root'@'192.168.200.1' IDENTIFIED BY '123456' WITH GRANT OPTION; FLUSH PRIVILEGES;\""
