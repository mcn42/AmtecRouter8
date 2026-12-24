REM
REM DOS file to set the classpath
REM 
REM Must be run in the directory containing the Amtrak.jar and Lib directories
REM
@echo off
SET CLASSPATH=Amtrak.jar
SET CLASSPATH=%CLASSPATH%;lib\mysql-connector-java-3.0.8-stable-bin.jar
SET CLASSPATH=%CLASSPATH%;lib\log4j-1.2.8.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\activation.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\commons-beanutils.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\commons-collections.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\commons-digester.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\commons-logging.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\jaas.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\jax-qname.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\jta-spec1_0_1.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\mail.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\namespace.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\relaxngDatatype.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jwsdp-shared\lib\xsdlib.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxb\lib\jaxb-api.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxb\lib\jaxb-impl.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxb\lib\jaxb-libs.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxb\lib\jaxb-xjc.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxp\lib\jaxb-api.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxp\lib\endorsed\dom.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxp\lib\endorsed\sax.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxp\lib\endorsedxalan.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxp\lib\endorsed\xercesImpl.jar
SET CLASSPATH=%CLASSPATH%;lib\jwsdp-1.3\jaxp\lib\endorsed\xsltc.jar
SET CLASSPATH=%CLASSPATH%;C:\Program Files\IBM\SQLLIB\java\db2jcc.jar
SET CLASSPATH=%CLASSPATH%;lib\junit3.8.1\junit.jar
@echo on


