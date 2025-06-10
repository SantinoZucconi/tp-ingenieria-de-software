package ar.uba.fi.ingsoft1.todo_template.fields;

import ar.uba.fi.ingsoft1.todo_template.field.FieldRepository;
import ar.uba.fi.ingsoft1.todo_template.field.FieldService;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;

public class FieldsServiceTest {
    @InjectMocks
    private FieldService fieldService;

    @Mock
    private FieldRepository fieldRepository;

    @Test
    public void givenOneField_whenTriesToCreate_ShouldBeCreated() {
        when(fieldRepository.existsById(1L)).thenReturn(false);

    }

}
