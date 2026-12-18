#!/bin/bash
setsid bash -c 'cd /home/project/bungee && exec java -Xmx512M -jar bungee.jar' > /home/project/bungee/boot.log 2>&1 < /dev/null &
setsid bash -c 'cd /home/project/server && exec java -Xmx1024M -jar server.jar nogui' > /home/project/server/boot.log 2>&1 < /dev/null &
exit 0
