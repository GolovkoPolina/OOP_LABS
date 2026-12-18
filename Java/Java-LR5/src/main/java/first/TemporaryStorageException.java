package first;

//только временные сбои связи допускают повтор операции
final class TemporaryStorageException extends RuntimeException { //наследуемся от стандартного класса исключений джава
    TemporaryStorageException(String message) { super(message); } //передаем смс конструкт
}
