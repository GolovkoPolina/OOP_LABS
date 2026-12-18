package first;
import java.time.LocalDate; //класс для хран данных без времени суток
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WarehouseServiceMockitoTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14); //пост дата
    @Test void срок_годности_проверяется_по_заданной_дате() {
        TimeSource time = mock(TimeSource.class); //интерф источника времени ИИ мок создает подставной обьект
        when(time.today()).thenReturn(TODAY);
        WarehouseService s = new WarehouseService(time, mock(RandomSource.class), mock(ProductRepository.class)); //вен - настраив его поведение
        assertFalse(s.isExpired(TODAY.plusDays(1)));
        assertFalse(s.isExpired(TODAY));
        assertTrue(s.isExpired(TODAY.minusDays(1)));
    }
    @Test void выбранная_ячейка_и_товар_сохраняются_один_раз() {
        TimeSource time = mock(TimeSource.class);
        RandomSource random = mock(RandomSource.class); //подставной генер
        ProductRepository repo = mock(ProductRepository.class); //репо подставное хранилище
        when(time.today()).thenReturn(TODAY);
        when(random.nextInt(5)).thenReturn(2); //некстинт должен вфыбрать случ число от 0-4
        Product p = ProductTest.product();
        WarehouseService s = new WarehouseService(time, random, repo);
        assertEquals(2, s.register(p, TODAY, new ShelfRule(), 5)); //регистрировать товар
        verify(repo, times(1)).save(same(p), eq(2)); //проверить что у хранилища repo ровно один раз вызвали метод save, передав именно товар p и номер ячейки 2
        verifyNoMoreInteractions(repo); //номо больше никаих взаимодействий
    }
    @Test void просроченный_товар_не_сохраняется() {
        TimeSource time = mock(TimeSource.class); when(time.today()).thenReturn(TODAY);
        ProductRepository repo = mock(ProductRepository.class);
        WarehouseService s = new WarehouseService(time, mock(RandomSource.class), repo);
        assertThrows(IllegalStateException.class, () -> s.register(ProductTest.product(), TODAY.minusDays(1), new ShelfRule(), 5));
        verifyNoInteractions(repo);
    }
}
