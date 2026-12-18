## Команды для защиты

```powershell
mvn clean test
```
Сборка проекта и запуск всех модульных тестов (ожидается 122 теста: 98 прежних и 24 новых).

```powershell
java -cp target/classes first.Lab5Demo
```
Демонстрация пяти структурных паттернов.

```powershell
java -cp target/classes first.ProxyBenchmark
```
Измерение числа обращений к источнику без кеша и с кешем, проверка истечения TTL.
