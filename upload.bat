@echo off
setlocal EnableExtensions DisableDelayedExpansion
title Relicbound - Upload to GitHub
cd /d "%~dp0"

set "DEFAULT_MESSAGE=Update Relicbound"
set "MESSAGE_FILE=%TEMP%\relicbound_commit_%RANDOM%%RANDOM%.txt"
set "RESULT=1"
rem Print long lists directly. Without this, Git opens a viewer that waits for keys.
set "GIT_PAGER=cat"

echo ============================================
echo   Relicbound - Upload to GitHub
echo ============================================
echo.

rem --- 1. Git -------------------------------------------------------------
git --version >nul 2>&1
if errorlevel 1 goto no_git

rem --- 2. Repository ------------------------------------------------------
if exist ".git" goto repository_ready
echo This folder is not a Git repository yet. Creating one...
git -c init.defaultBranch=main init
if errorlevel 1 goto init_failed
git symbolic-ref HEAD refs/heads/main
if errorlevel 1 goto init_failed
echo.

:repository_ready
git rev-parse --git-dir >nul 2>&1
if errorlevel 1 goto broken_repository

set "BRANCH="
for /f "delims=" %%B in ('git symbolic-ref --quiet --short HEAD') do set "BRANCH=%%B"
if not defined BRANCH goto no_branch

git ls-files --unmerged > "%MESSAGE_FILE%" 2>nul
for %%F in ("%MESSAGE_FILE%") do if %%~zF GTR 0 goto unfinished_merge

rem --- 3. Name and email that Git writes into commits ---------------------
git config user.name >nul 2>&1
if errorlevel 1 goto ask_name
goto check_email

:ask_name
echo Git needs a name to put on your commits. It will be public on GitHub.
echo Leave it blank to cancel.
call :ask "Your name or GitHub username: "
if not defined INPUT goto cancelled
setlocal EnableDelayedExpansion
git config user.name "!INPUT:"=!"
endlocal

:check_email
git config user.email >nul 2>&1
if errorlevel 1 goto ask_email
goto check_remote

:ask_email
echo Git needs an email for your commits. It will be public too.
echo GitHub offers a private address under Settings ^> Emails.
call :ask "Your email: "
if not defined INPUT goto cancelled
setlocal EnableDelayedExpansion
git config user.email "!INPUT:"=!"
endlocal

rem --- 4. GitHub address --------------------------------------------------
:check_remote
git remote get-url origin >nul 2>&1
if not errorlevel 1 goto remote_ready

:ask_remote
echo.
echo Paste your GitHub repository address, for example:
echo   https://github.com/YOUR-NAME/YOUR-REPOSITORY.git
echo Leave it blank to cancel.
call :ask "Repository URL: "
if not defined INPUT goto cancelled
setlocal EnableDelayedExpansion
set "URL=!INPUT:"=!"
set "URL=!URL: =!"
set "VALID="
if /i "!URL:~0,19!"=="https://github.com/" if not "!URL:~19!"=="" set "VALID=1"
if /i "!URL:~0,15!"=="git@github.com:" if not "!URL:~15!"=="" set "VALID=1"
if not defined VALID (
    endlocal
    echo.
    echo That is not a GitHub repository address. It must start with
    echo https://github.com/ or git@github.com: and must not contain a password or token.
    goto ask_remote
)
git remote add origin "!URL!"
if errorlevel 1 (
    endlocal
    goto remote_failed
)
endlocal

:remote_ready
echo.
echo Branch:     %BRANCH%
echo Repository:
git remote get-url origin
echo.

rem --- 5. Stage -----------------------------------------------------------
git add --all
if errorlevel 1 goto stage_failed
rem Windows does not store this flag, and Linux and GitHub Actions need it.
if exist gradlew git update-index --chmod=+x gradlew >nul 2>&1

git diff --cached --quiet
if errorlevel 2 goto stage_failed
if errorlevel 1 goto ask_message
echo There are no new changes to commit.
git rev-parse --verify --quiet HEAD >nul
if errorlevel 1 goto nothing_to_upload
goto sync

rem --- 6. Commit ----------------------------------------------------------
:ask_message
echo Files to be committed:
git diff --cached --name-status
echo.
echo Describe this change, or press Enter to use "%DEFAULT_MESSAGE%".
call :ask "Commit message: "
if not defined INPUT set "INPUT=%DEFAULT_MESSAGE%"
rem The message goes through a file so that quotes and symbols are safe.
setlocal EnableDelayedExpansion
> "!MESSAGE_FILE!" echo.!INPUT!
endlocal
echo.
git commit --quiet --file="%MESSAGE_FILE%"
if errorlevel 1 goto commit_failed
echo Changes committed.

rem --- 7. Compare with GitHub before pushing ------------------------------
:sync
echo.
echo Contacting GitHub. A sign-in window may open the first time...
git fetch origin
if errorlevel 1 goto fetch_failed

git rev-parse --verify --quiet "refs/remotes/origin/%BRANCH%" >nul
if errorlevel 1 goto push

git merge-base --is-ancestor "refs/remotes/origin/%BRANCH%" HEAD
if not errorlevel 1 goto push

git merge-base HEAD "refs/remotes/origin/%BRANCH%" >nul 2>&1
if errorlevel 1 goto unrelated_history

echo GitHub has commits that this folder does not. Merging them in...
git merge --no-edit "refs/remotes/origin/%BRANCH%"
if errorlevel 1 goto merge_failed
goto push

:unrelated_history
echo.
echo The GitHub repository already contains files that did not come from this
echo folder. This is normal if you created it with a README or a license.
echo.
echo They can be combined. All existing GitHub commits are kept in the history.
echo If the same file exists in both places, the version in this folder is used.
call :ask "Combine them now? [y/N]: "
if not defined INPUT goto cancelled
setlocal EnableDelayedExpansion
set "ANSWER=!INPUT:"=!"
if /i "!ANSWER!"=="y" (
    endlocal
    goto combine
)
if /i "!ANSWER!"=="yes" (
    endlocal
    goto combine
)
endlocal
goto cancelled

:combine
git merge --no-edit --allow-unrelated-histories --strategy-option=ours "refs/remotes/origin/%BRANCH%"
if errorlevel 1 goto merge_failed

rem --- 8. Push. Never forced, so GitHub refuses it if history would be lost.
:push
echo.
echo Uploading...
git push --set-upstream origin "%BRANCH%"
if errorlevel 1 goto push_failed

set "RESULT=0"
goto finish

rem --- Errors -------------------------------------------------------------
:no_git
echo ERROR: Git is not installed, or Windows cannot find it.
echo Install it from https://git-scm.com/download/win and run this file again.
goto finish

:init_failed
echo ERROR: The Git repository could not be created in this folder.
goto finish

:broken_repository
echo ERROR: Git cannot read the repository in this folder.
echo The message from Git is:
git status
goto finish

:no_branch
echo ERROR: No branch is checked out. Run "git switch main" and try again.
goto finish

:unfinished_merge
echo ERROR: An earlier merge has conflicts that are not resolved.
echo Fix the files below, or run "git merge --abort" to undo the merge.
git diff --name-only --diff-filter=U
goto finish

:remote_failed
echo ERROR: The GitHub address could not be saved.
goto finish

:stage_failed
echo ERROR: Git could not stage the files. See the message above.
goto finish

:nothing_to_upload
echo ERROR: There are no commits and no files to upload.
goto finish

:commit_failed
echo ERROR: The commit failed. See the message above.
goto finish

:fetch_failed
echo.
echo ERROR: GitHub could not be reached, or the repository was not found.
echo  - Check your internet connection.
echo  - Check that the repository exists and that you can access it.
echo  - To change a wrong address, run: git remote remove origin
echo    and then run this file again.
echo Your changes are committed on this computer. Nothing is lost.
goto finish

:merge_failed
git merge --abort >nul 2>&1
echo.
echo ERROR: Changes on GitHub conflict with changes in this folder.
echo The merge was undone. Nothing on GitHub was changed.
echo Merge the branch "origin/%BRANCH%" by hand, then run this file again.
goto finish

:push_failed
echo.
echo ERROR: GitHub did not accept the upload. See the message above.
echo  - "Permission denied" or "403": sign in with an account that can write there.
echo  - "workflow scope": your access token also needs the "workflow" permission.
echo  - "rejected": someone pushed at the same time. Run this file again.
echo Your changes are committed on this computer. Nothing is lost.
goto finish

:cancelled
echo.
echo Cancelled. Nothing was uploaded.
goto finish

:finish
if exist "%MESSAGE_FILE%" del /q "%MESSAGE_FILE%" >nul 2>&1
echo.
echo ============================================
if "%RESULT%"=="0" echo   UPLOAD SUCCEEDED
if not "%RESULT%"=="0" echo   UPLOAD FAILED
echo ============================================
echo.
pause
exit /b %RESULT%

rem --- Asks a question. INPUT is left undefined if the answer is blank. ---
:ask
set "INPUT="
set /p "INPUT=%~1"
if not defined INPUT exit /b 0
setlocal EnableDelayedExpansion
set "TRIMMED=!INPUT: =!"
if not "!TRIMMED!"=="" (
    endlocal
    exit /b 0
)
endlocal
set "INPUT="
exit /b 0
