@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Maven2 Start Up Batch script
@REM
@REM Required ENV vars:
@REM JAVA_HOME - location of a JDK home dir
@REM
@REM Optional ENV vars
@REM MAVEN_OPTS - parameters passed to the Java VM when running Maven
@REM     e.g. to debug Maven itself, use
@REM       MAVEN_OPTS=-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=8000
@REM MAVEN_SKIP_RC - flag to disable loading of mavenrc files
@REM ----------------------------------------------------------------------------

@REM Begin all REM lines with '@' in case CMD.EXE disables echo
@REM The full call to set this script up for non-Windows OS would be:
@REM    @set PATH=%PATH%;%MAVEN_HOME%\bin;
@REM The above assumes that Maven is in your PATH, otherwise change
@REM accordingly to point to the Maven home.

@setlocal

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@REM Find the project base dir, i.e. the directory containing the .mvn folder
@REM Fallback to current working directory if not found.

set FALLBACK_PROJECT_BASEDIR=%CD%
set PROJECT_BASEDIR=%FALLBACK_PROJECT_BASEDIR%

if exist "%APP_HOME%\..\.mvn" (
    set PROJECT_BASEDIR=%APP_HOME%\..
)

cd /d "%PROJECT_BASEDIR%"

if exist "%PROJECT_BASEDIR%\.mvn\jvm.config" (
    set MAVEN_JAVA_EXE=
    for /f "usebackq delims=" %%a in ("%PROJECT_BASEDIR%\.mvn\jvm.config") do (
        if not defined MAVEN_JAVA_EXE (
            set MAVEN_JAVA_EXE=%%a
        )
    )
)

if not defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=%JAVA_HOME%\bin\java.exe
if exist "%JAVA_EXE%" goto init

:findJavaFromJavaHome

set JAVA_HOME=
set JAVA_EXE=javac.exe
for %%e in (%PATH%) do if exist "%%e\%JAVA_EXE%" set JAVA_HOME=%%e\..

if not defined JAVA_HOME goto error

set JAVA_EXE=%JAVA_HOME%\bin\java.exe

if exist "%JAVA_EXE%" goto init

:error
echo Error: JAVA_HOME is not defined correctly. >&2
echo We cannot execute %JAVA_EXE% >&2
exit /b 1

:init

if not "%MAVEN_SKIP_RC%"=="" goto skipRcPre
@REM Check for pre script, if present, run it
if exist "%PROJECT_BASEDIR%\.mvn\mavenrc_pre.cmd" call "%PROJECT_BASEDIR%\.mvn\mavenrc_pre.cmd"

:skipRcPre

set WRAPPER_JAR="%PROJECT_BASEDIR%\.mvn\wrapper\maven-wrapper.jar"

if not exist %WRAPPER_JAR% (
    echo Could not find %WRAPPER_JAR%
    echo Please ensure you have the full maven-wrapper distribution
    exit /b 1
)

set MAVEN_CMD_LINE_ARGS=%*

"%JAVA_EXE%" %MAVEN_OPTS% %MAVEN_DEBUG_OPTS% -classpath %WRAPPER_JAR% -Dmaven.multiModuleProjectDirectory=%PROJECT_BASEDIR% org.apache.maven.wrapper.MavenWrapperMain %MAVEN_CMD_LINE_ARGS%
:end
@REM Check for post script, if present, run it
if "%MAVEN_SKIP_RC%"=="" goto skipRcPost
if exist "%PROJECT_BASEDIR%\.mvn\mavenrc_post.cmd" call "%PROJECT_BASEDIR%\.mvn\mavenrc_post.cmd"
:skipRcPost
@REM End of script