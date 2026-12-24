#!/bin/ksh
#
# router.sh -- start the Gateway router
#
# 12/25/03  P Argenio  Created
#  2/2/04              Added loop & ksh
# 09/22/2017 BB        Set Time Zone
# 01/12/2022 BB        UN-2495 remove cctip_tail.log for log4j2 upgrade
# 01/09/2026 MCN       Removed restart loop (not helpful)
#                       Case 1: Java process freezes, but does not terminate
#                       Case 2: A startup error causes a useless infinite loop

VERSION="06/14/05 (06/14/05 13:03:59)"

ROUTER_BASE=/local/pscc/release/router/router
HOME_BASE=/usr/home/psccqa/router
# set time zone. Java 1.7 needs it.
TZ='America/New_York'; export TZ

rm $HOME_BASE/cctip_tail.log

if [ ! -e "$HOME_BASE/output" ]; then
    mkdir $HOME_BASE/output
fi

cd $ROUTER_BASE
java -cp "Amtrak.jar:lib/*" -Dlog4j.configurationFile=config/cctip_log4j.xml com.amtrak.cctip.CCTIPRouter $ROUTER_BASE/config $HOME_BASE/output
sleep 3
