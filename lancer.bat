@echo off
rem ============================================================
rem  lancer.bat : raccourcis vers les commandes Maven
rem  Utilisation : .\lancer.bat <cible> [arguments]
rem ============================================================

rem --- on se place toujours a la racine du projet (la ou est le pom.xml) ---
cd /d "%~dp0"

if "%1"=="tests"    goto tests
if "%1"=="console"  goto console
if "%1"=="bench"    goto bench
if "%1"=="fx"       goto fx
if "%1"=="serveur"  goto serveur
if "%1"=="texte"    goto texte
if "%1"=="auto"     goto auto
if "%1"=="clientfx" goto clientfx
if "%1"=="enligne"  goto enligne
goto aide

:tests
call mvn -q test-compile || goto erreur
java -cp "target/classes;target/test-classes" test.TestJeu
java -cp "target/classes;target/test-classes" test.TestProtocole
java -cp "target/classes;target/test-classes" test.TestEtatClient
java -cp "target/classes;target/test-classes" test.TestSimulateurTour
java -cp "target/classes;target/test-classes" test.TestHistorique
java -cp "target/classes;target/test-classes" test.TestResultatPartie
java -cp "target/classes;target/test-classes" test.TestStatistiques
java -cp "target/classes;target/test-classes" test.TestFiltreChat
goto fin

:console
call mvn -q compile exec:java@console
goto fin

:bench
call mvn -q compile exec:java@bench
goto fin

:fx
call mvn -q javafx:run
goto fin

:serveur
rem exemple : .\lancer.bat serveur 2 3 EXPERT 70 variante   (2 humains, 3 bots, niveau EXPERT, seuil 70, variante : true)
call mvn -q complie exec:java@serveur "-Dexec.args=%2 %3 %4 %5 %6"
goto fin

:texte
call mvn -q compile exec:java@texte "-Dexec.args=%2"
goto fin

:auto
rem exemple : .\lancer.bat auto Robot1
call mvn -q compile exec:java@auto "-Dexec.args=%2"
goto fin

:clientfx
call mvn -q javafx:run@clientfx
goto fin

:enligne
call mvn -q javafx:run@enligne
goto fin

:aide
echo.
echo Utilisation : .\lancer.bat ^<cible^> [arguments]
echo.
echo   tests              tests unitaires (TestJeu, TestProtocole, TestEtatClient, TestSimulateurTour, TestHistorique, TestResultatPartie, TestFiltreChat, TestStatistiques)
echo   console            le jeu en console
echo   bench              le benchmark des bots
echo   fx                 le jeu graphique en local
echo   serveur H B  [NIVEAU]  [SEUIL] [variante]     
echo                        le serveur de jeu (H humains, B bots)
echo   texte [adresse]    un client a la main
echo   auto PSEUDO        un client automatique
echo   clientfx           la console de debogage du protocole
echo   enligne            le jeu graphique en ligne
echo.
goto fin

:erreur
echo.
echo *** La compilation a echoue : rien n'a ete lance. ***

:fin