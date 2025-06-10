package ar.uba.fi.ingsoft1.todo_template.common.exception;

public class ItemAlreadyExistsException extends Exception {
    public ItemAlreadyExistsException(String entity) {
        super(String.format("This %s already exists", entity));
    }
}
