@echo off
setlocal
pushd "%~dp0"
call mvn -B "-Dsurefire.suiteXmlFile=src/test/resources/suites/testng-suite.xml" test
set "exitCode=%errorlevel%"
popd
pause
exit /b %exitCode%
