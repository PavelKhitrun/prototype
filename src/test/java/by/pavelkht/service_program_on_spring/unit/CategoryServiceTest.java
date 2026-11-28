package by.pavelkht.service_program_on_spring.unit;

import by.pavelkht.service_program_on_spring.ServiceProgramOnSpringApplication;
import by.pavelkht.service_program_on_spring.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

@SpringBootTest(classes = ServiceProgramOnSpringApplication.class)
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class CategoryServiceTest {
    private final CategoryService categoryService;

    @Test
    public void testFindAll() {
         categoryService.findAllCategories();
    }
}
