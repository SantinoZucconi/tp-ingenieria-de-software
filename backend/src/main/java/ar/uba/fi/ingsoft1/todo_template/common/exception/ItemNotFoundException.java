package ar.uba.fi.ingsoft1.todo_template.common.exception;

public class ItemNotFoundException extends Exception {
    public ItemNotFoundException(String entity) {
        super(String.format("Failed to find %s", entity));
    }
}
