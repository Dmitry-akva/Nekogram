Исправление ошибок компиляции коммита 761904e

1. Распакуйте архив в корень локального клона Nekogram (рядом с папками .git и TMessagesProj).
2. Откройте PowerShell в корне репозитория.
3. Выполните:

   powershell -ExecutionPolicy Bypass -File .\apply-compile-fix-v3.ps1

Скрипт:
- добавляет org.lsposed.hiddenapibypass:hiddenapibypass:6.2 в зависимости модуля TMessagesProj;
- удаляет из PushHelper.java обращение к отсутствующему SharedConfig.lastUpdateCheckTime;
- удаляет RegDateHelper.java только после проверки, что другие Java/Kotlin-файлы на него не ссылаются.

Если найдутся ссылки на RegDateHelper, скрипт остановится до внесения любых изменений и выведет эти ссылки. В таком случае не удаляйте файл вручную: передайте вывод диагностики.

После успешного выполнения откройте GitHub Desktop. Должны появиться изменения в build.gradle и PushHelper.java, а также удаление RegDateHelper.java. Проверьте изменения, выполните Commit to main и Push origin. Затем запустите Actions -> Build -> Run workflow для main.

Скрипт не запускает сборку и не гарантирует её успешное завершение: он устраняет именно три ошибки, показанные в логе коммита 761904e.
