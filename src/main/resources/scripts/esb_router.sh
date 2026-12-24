#!/bin/ksh
#
# esb_router.sh -- start the ESB Gateway router
#
#  6/16/17  BB         Cloned from router.sh for ESBRouter
# 01/12/2022 BB        UN-2495 remove esb_cctip_tail.log for log4j2 upgrade
# 01/09/2026 MCN       Removed restart loop (not helpful)
#                       Case 1: Java process freezes, but does not terminate
#                       Case 2: A startup error causes a useless infinite loop

VERSION="Version %G% (%H%) %U%"

ROUTER_BASE=/local/pscc/release/router/router
HOME_BASE=/usr/home/psccqa/router
CONSOLE=$(hostname)

rm $HOME_BASE/esb_router_tail.log

cd $ROUTER_BASE
java -cp "Amtrak.jar:lib/*" -Dlog4j.configurationFile=config/ats_log4j.xml -Dcom.sun.xml.bind.v2.bytecode.ClassTailor.noOptimize=true \
  com.amtrak.cctip.ESBRouter $ROUTER_BASE/config $CONSOLE
sleep 3

