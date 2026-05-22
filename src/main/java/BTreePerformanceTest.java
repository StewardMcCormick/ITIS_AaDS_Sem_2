import BTree.TestingBTree;

import java.util.*;
import java.text.DecimalFormat;

public class BTreePerformanceTest {

	public static void main(String[] args) {
		DecimalFormat df = new DecimalFormat("#.##");

		System.out.println("╔════════════════════════════════════════════════════════════════╗");
		System.out.println("║                   ТЕСТИРОВАНИЕ B-ДЕРЕВА                         ║");
		System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

		// Параметры тестирования
		int treeDegree = 6;
		int totalElements = 10000;
		int searchCount = 100;
		int deleteCount = 1000;

		System.out.printf("Параметры тестирования:\n");
		System.out.printf("  Степень дерева (t): %d\n", treeDegree);
		System.out.printf("  Всего элементов: %d\n", totalElements);
		System.out.printf("  Поиск элементов: %d\n", searchCount);
		System.out.printf("  Удаление элементов: %d\n\n", deleteCount);

		TestingBTree bTree = new TestingBTree(treeDegree);

		// Генерация тестовых данных
		Random random = new Random(42);
		int[] numbers = new int[totalElements];
		for (int i = 0; i < totalElements; i++) {
			numbers[i] = random.nextInt(1000000);
		}

		// Тест вставки
		System.out.println("┌────────────────────────────────────────────────────────────────┐");
		System.out.println("│ 1. ТЕСТ ВСТАВКИ                                               │");
		System.out.println("└────────────────────────────────────────────────────────────────┘");

		long[] insertTimes = new long[totalElements];
		int[] insertOps = new int[totalElements];

		long startTotal = System.nanoTime();
		for (int i = 0; i < totalElements; i++) {
			bTree.resetOperations();
			long start = System.nanoTime();
			bTree.insert(numbers[i], numbers[i]);
			long end = System.nanoTime();

			insertTimes[i] = end - start;
			insertOps[i] = (int) bTree.getOperationCount();

			if ((i + 1) % 2000 == 0) {
				System.out.printf("  Прогресс: %d/%d (%.0f%%)\n",
						i + 1, totalElements, (i + 1) * 100.0 / totalElements);
			}
		}
		long totalInsertTime = System.nanoTime() - startTotal;

		double avgInsertTime = calculateAverage(insertTimes) / 1000.0;
		double avgInsertOps = calculateAverage(insertOps);
		double medianInsertTime = calculateMedian(insertTimes) / 1000.0;
		double p95InsertTime = calculatePercentile(insertTimes, 95) / 1000.0;

		System.out.printf("\nРезультаты вставки %d элементов:\n", totalElements);
		System.out.printf("  ├─ Среднее время: %8.2f мкс\n", avgInsertTime);
		System.out.printf("  ├─ Медиана времени: %6.2f мкс\n", medianInsertTime);
		System.out.printf("  ├─ 95-й перцентиль: %6.2f мкс\n", p95InsertTime);
		System.out.printf("  ├─ Среднее операций: %8.2f\n", avgInsertOps);
		System.out.printf("  └─ Общее время: %9.2f мс\n", totalInsertTime / 1_000_000.0);

		// Тест поиска
		System.out.println("\n┌────────────────────────────────────────────────────────────────┐");
		System.out.println("│ 2. ТЕСТ ПОИСКА                                               │");
		System.out.println("└────────────────────────────────────────────────────────────────┘");

		int[] searchKeys = new int[searchCount];
		for (int i = 0; i < searchCount; i++) {
			searchKeys[i] = numbers[random.nextInt(totalElements)];
		}

		long[] searchTimes = new long[searchCount];
		int[] searchOps = new int[searchCount];
		int foundCount = 0;

		for (int i = 0; i < searchCount; i++) {
			bTree.resetOperations();
			long start = System.nanoTime();
			boolean found = bTree.search(searchKeys[i]);
			long end = System.nanoTime();

			searchTimes[i] = end - start;
			searchOps[i] = (int) bTree.getOperationCount();
			if (found) foundCount++;
		}

		double avgSearchTime = calculateAverage(searchTimes) / 1000.0;
		double avgSearchOps = calculateAverage(searchOps);

		System.out.printf("\nРезультаты поиска %d элементов:\n", searchCount);
		System.out.printf("  ├─ Среднее время: %8.2f мкс\n", avgSearchTime);
		System.out.printf("  ├─ Среднее операций: %8.2f\n", avgSearchOps);
		System.out.printf("  └─ Найдено элементов: %d/%d (%.0f%%)\n",
				foundCount, searchCount, foundCount * 100.0 / searchCount);

		// Тест удаления
		System.out.println("\n┌────────────────────────────────────────────────────────────────┐");
		System.out.println("│ 3. ТЕСТ УДАЛЕНИЯ                                              │");
		System.out.println("└────────────────────────────────────────────────────────────────┘");

		int[] deleteKeys = new int[deleteCount];
		for (int i = 0; i < deleteCount; i++) {
			deleteKeys[i] = numbers[random.nextInt(totalElements)];
		}

		long[] deleteTimes = new long[deleteCount];
		int[] deleteOps = new int[deleteCount];

		startTotal = System.nanoTime();
		for (int i = 0; i < deleteCount; i++) {
			bTree.resetOperations();
			long start = System.nanoTime();
			bTree.delete(deleteKeys[i]);
			long end = System.nanoTime();

			deleteTimes[i] = end - start;
			deleteOps[i] = (int) bTree.getOperationCount();

			if ((i + 1) % 200 == 0) {
				System.out.printf("  Прогресс: %d/%d (%.0f%%)\n",
						i + 1, deleteCount, (i + 1) * 100.0 / deleteCount);
			}
		}
		long totalDeleteTime = System.nanoTime() - startTotal;

		double avgDeleteTime = calculateAverage(deleteTimes) / 1000.0;
		double avgDeleteOps = calculateAverage(deleteOps);
		double medianDeleteTime = calculateMedian(deleteTimes) / 1000.0;

		System.out.printf("\nРезультаты удаления %d элементов:\n", deleteCount);
		System.out.printf("  ├─ Среднее время: %8.2f мкс\n", avgDeleteTime);
		System.out.printf("  ├─ Медиана времени: %6.2f мкс\n", medianDeleteTime);
		System.out.printf("  ├─ Среднее операций: %8.2f\n", avgDeleteOps);
		System.out.printf("  └─ Общее время: %9.2f мс\n", totalDeleteTime / 1_000_000.0);

		// Итоговая статистика
		System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
		System.out.println("║                    ИТОГОВАЯ СТАТИСТИКА                          ║");
		System.out.println("╚════════════════════════════════════════════════════════════════╝");

		System.out.println("\n┌─────────────────────┬──────────────┬────────────────┬──────────┐");
		System.out.println("│ Операция            │ Время (мкс)  │ Операций       │ Произв-ть │");
		System.out.println("├─────────────────────┼──────────────┼────────────────┼──────────┤");
		System.out.printf ("│ Вставка             │ %9.2f    │ %12.2f │ %7d  │\n",
				avgInsertTime, avgInsertOps, (int)(totalElements / (totalInsertTime / 1e9)));
		System.out.printf ("│ Поиск               │ %9.2f    │ %12.2f │ %7d  │\n",
				avgSearchTime, avgSearchOps, (int)(searchCount / (totalInsertTime / 1e9)));
		System.out.printf ("│ Удаление            │ %9.2f    │ %12.2f │ %7d  │\n",
				avgDeleteTime, avgDeleteOps, (int)(deleteCount / (totalDeleteTime / 1e9)));
		System.out.println("└─────────────────────┴──────────────┴────────────────┴──────────┘");

		// Визуализация распределения операций
		System.out.println("\nРаспределение количества операций при вставке:");
		printHistogram(insertOps);

		// Дополнительная информация
		System.out.println("\nДополнительная информация:");
		System.out.printf("  Степень дерева (t): %d\n", treeDegree);
		System.out.printf("  Макс. ключей в узле: %d\n", 2 * treeDegree - 1);
		System.out.printf("  Мин. ключей в узле (кроме корня): %d\n", treeDegree - 1);
		System.out.printf("  Ожидаемая высота дерева: ~%d\n",
				(int)Math.ceil(Math.log(totalElements) / Math.log(2 * treeDegree - 1)));
	}

	private static double calculateAverage(long[] values) {
		long sum = 0;
		for (long v : values) sum += v;
		return (double) sum / values.length;
	}

	private static double calculateAverage(int[] values) {
		long sum = 0;
		for (int v : values) sum += v;
		return (double) sum / values.length;
	}

	private static double calculateMedian(long[] values) {
		long[] sorted = values.clone();
		Arrays.sort(sorted);
		if (sorted.length % 2 == 0) {
			return (sorted[sorted.length/2 - 1] + sorted[sorted.length/2]) / 2.0;
		} else {
			return sorted[sorted.length/2];
		}
	}

	private static double calculatePercentile(long[] values, int percentile) {
		long[] sorted = values.clone();
		Arrays.sort(sorted);
		int index = (int) Math.ceil(percentile / 100.0 * sorted.length) - 1;
		return sorted[Math.max(0, Math.min(index, sorted.length - 1))];
	}

	private static void printHistogram(int[] data) {
		// Группируем данные
		Map<Integer, Integer> frequency = new TreeMap<>();
		for (int value : data) {
			// Округляем до ближайших 5
			int bucket = ((value + 2) / 5) * 5;
			frequency.put(bucket, frequency.getOrDefault(bucket, 0) + 1);
		}

		int maxCount = frequency.values().stream().max(Integer::compare).orElse(1);
		int scale = maxCount / 20; // Масштаб гистограммы

		for (Map.Entry<Integer, Integer> entry : frequency.entrySet()) {
			int barLength = Math.max(1, entry.getValue() / Math.max(1, scale));
			System.out.printf("  %3d-%-3d: %s (%d)\n",
					entry.getKey(), entry.getKey() + 4,
					"█".repeat(Math.min(barLength, 40)),
					entry.getValue());
		}
	}
}