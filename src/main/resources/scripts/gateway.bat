rem
rem Obey file to run the ats portion of the router
rem
:LOOP
c:
cd \router\%1
if exist SETCP.BAT GOTO CLASSPATH

rem
rem No classpath set.
rem
if %2xx==xx GOTO NODEBUG
c:\j2sdk1.4.1_02\bin\java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=%2,suspend=n -cp amtrak.jar com.amtrak.cctip.ATSRouter config data %1 Arrow LMS 
GOTO END
:NODEBUG
c:\j2sdk1.4.1_02\bin\java -cp amtrak.jar com.amtrak.cctip.ATSRouter config data %1 Arrow LMS 
:GOTO END

rem
rem classpath batch file
rem
:CLASSPATH
call setcp.bat
if %2xx==xx GOTO NODEBUG
c:\j2sdk1.4.2_05\bin\java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=%2,suspend=n com.amtrak.cctip.ATSRouter config %1
GOTO END
:NODEBUG
c:\j2sdk1.4.2_05\bin\java com.amtrak.cctip.ATSRouter config %1
:GOTO END

:END
cd \router
GOTO LOOP
