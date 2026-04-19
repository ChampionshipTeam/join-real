# rebase_branches.ps1

# Сохраняем текущую ветку
$initialBranch = git branch --show-current
if ([string]::IsNullOrWhiteSpace($initialBranch)) { $initialBranch = "main" }

Write-Host "--- Начало процесса обновления веток ---" -ForegroundColor Blue

# Обновляем origin/main
Write-Host "Обновление origin/main..."
git fetch origin main

# Получаем список локальных веток (исключая основные)
$branches = git branch --format="%(refname:short)" | Where-Object { $_ -ne "main" -and $_ -ne "master" }

foreach ($branch in $branches) {
    Write-Host "`nОбработка ветки: $branch" -ForegroundColor Cyan
    
    # Переключаемся на ветку
    git checkout "$branch" 2>$null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Не удалось переключиться на $branch" -ForegroundColor Red
        continue
    }

    # Пытаемся отребейзить
    Write-Host "Ребейз на origin/main..."
    git rebase origin/main 2>$null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Конфликты при ребейзе $branch. Пропускаем..." -ForegroundColor Yellow
        git rebase --abort 2>$null
        continue
    }

    # Проверяем, есть ли уникальные коммиты в этой ветке относительно origin/main
    $uniqueCount = git rev-list --count "origin/main..$branch"
    
    if ($uniqueCount -eq 0) {
        # Ветка полностью поглощена или идентична origin/main
        $answer = Read-Host "Ветка '$branch' идентична origin/main. Удалить её? [y/n]"
        if ($answer -eq 'y') {
            git checkout main 2>$null
            git branch -D "$branch"
            Write-Host "Ветка $branch удалена." -ForegroundColor Green
        }
    } else {
        Write-Host "Ветка $branch успешно отребейжена, осталось уникальных коммитов: $uniqueCount" -ForegroundColor Gray
    }
}

# Возвращаемся в начало
Write-Host "`nВозврат на исходную ветку ($initialBranch)..." -ForegroundColor Blue
git checkout "$initialBranch" 2>$null
Write-Host "Завершено!" -ForegroundColor Green
