
mvn clean test

Демонстрация паттернов и измерения (после успешной сборки):

java -cp target/classes first.Lab4Demo
java -cp target/classes first.PoolBenchmark | Tee-Object -FilePath POOL_RESULTS_LOCAL.txt

