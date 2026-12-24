rem
rem Obey file to run the ats portion of the router
rem
c:
cd \router
c:\j2sdk1.4.1_02\bin\java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=10002,suspend=n -cp amtrak.jar com.amtrak.cctip.ATSRouter c:\router\config c:\router\data Arrow LMS
