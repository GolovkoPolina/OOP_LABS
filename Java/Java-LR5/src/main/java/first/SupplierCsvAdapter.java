package first;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class SupplierCsvAdapter implements PriceSource {
    private final SupplierCsv supplier;
    SupplierCsvAdapter(SupplierCsv supplier) { this.supplier = Objects.requireNonNull(supplier); }

    public List<PriceEntry> load() {
        SupplierCsv.Response response = supplier.download();
        //SupplierCsv.Response response переменная в которую записываем ответ поставщика
        //supplier.download() вызываем загрузку данных
        if (response.code() != 0)
            throw new IllegalStateException("Ошибка поставщика, код " + response.code());
        try {
            String[] lines = response.csv().split("\\R"); //разд csv на строки
            List<String> header = split(lines[0]);
            int sku = column(header, "vendor_sku"), name = column(header, "title"); //опред номер столбцов
            int price = column(header, "unit_price"), weight = column(header, "weight_lb");
            List<PriceEntry> result = new ArrayList<>(); //резалт пуст список куда будем склад преобр товары
            for (int i = 1; i < lines.length; i++) {
                if (lines[i].isBlank()) continue;
                List<String> row = split(lines[i]); //row список значений одного товара
                if (row.size() != header.size()) throw new IllegalArgumentException("Число полей");
                result.add(new PriceEntry(row.get(sku), row.get(name), //преобразователь 
                    Double.parseDouble(row.get(price).replace(',', '.')),
                    Double.parseDouble(row.get(weight).replace(',', '.')) * 0.45359237));
            }
            return List.copyOf(result);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Некорректный CSV поставщика", e);
        }
    }

    private static int column(List<String> header, String name) {
        int index = header.indexOf(name);
        if (index < 0) throw new IllegalArgumentException("Нет поля " + name);
        return index;
    }

    // CSV с запятой-разделителем кавычками и удвоенными кавычками
    //по контракту поставщика одна запись занимает одну строку
    private static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append(c); i++;
                } else quoted = !quoted;
            } else if (c == ',' && !quoted) {
                fields.add(field.toString().trim()); field.setLength(0);
            } else field.append(c);
        }
        if (quoted) throw new IllegalArgumentException("Незакрытые кавычки");
        fields.add(field.toString().trim());
        return fields;
    }
}
