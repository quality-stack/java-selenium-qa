@echo off
setlocal
pushd "%~dp0.."
call mvn -B "-Dsurefire.suiteXmlFile=src/test/resources/suites/testng-framework-suite.xml" test
set "exitCode=%errorlevel%"
popd
exit /b %exitCode%
