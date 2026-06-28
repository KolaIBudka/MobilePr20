package com.example.pr20kablukovpr23_102;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Адаптер для GridView, управляющий логикой игры "Найди пару".
 */
public class GridAdapter extends BaseAdapter {
    private Context mContext;
    private Integer mCols, mRows;
    private ArrayList<String> arrPict; // Массив имен ресурсов картинок
    private String PictureCollection; // Префикс для имен ресурсов картинок
    private Resources mRes; // Доступ к ресурсам приложения

    // Состояния ячейки: открыта, закрыта или удалена (пара найдена)
    private static enum Status {CELL_OPEN, CELL_CLOSE, CELL_DELETE};
    private ArrayList<Status> arrStatus; // Список состояний для каждой ячейки

    public GridAdapter(Context context, int cols, int rows) {
        mContext = context;
        mCols = cols;
        mRows = rows;
        arrPict = new ArrayList<>();
        arrStatus = new ArrayList<>();

        // Базовое имя ресурсов (предполагается наличие файлов animal0, animal1 и т.д. в drawable)
        PictureCollection = "logo";
        mRes = mContext.getResources();

        makePictArray(); // Формируем массив парных картинок
        closeAllCells(); // Изначально все ячейки закрыты
    }

    /**
     * Создает список имен ресурсов, добавляя каждую картинку дважды для создания пар.
     */
    private void makePictArray() {
        arrPict.clear();
        // Добавляем по две одинаковые картинки
        for (int i = 0; i < ((mCols * mRows) / 2); i++) {
            arrPict.add(PictureCollection + i);
            arrPict.add(PictureCollection + i);
        }
        // Перемешиваем картинки в случайном порядке
        Collections.shuffle(arrPict);
    }

    /**
     * Устанавливает начальное состояние "закрыто" для всех ячеек.
     */
    private void closeAllCells() {
        arrStatus.clear();
        for (int i = 0; i < mCols * mRows; i++) {
            arrStatus.add(Status.CELL_CLOSE);
        }
    }

    @Override
    public int getCount() {
        return mCols * mRows; // Общее количество ячеек в сетке
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    /**
     * Создает или обновляет View для каждой ячейки сетки.
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView view;

        if (convertView == null)
            view = new ImageView(mContext);
        else
            view = (ImageView) convertView;

        // Настройка внешнего вида изображения
        view.setLayoutParams(new ViewGroup.LayoutParams(150, 150));
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setPadding(8, 8, 8, 8);

        // Отображение картинки в зависимости от состояния ячейки
        switch (arrStatus.get(position)) {
            case CELL_OPEN:
                // Если ячейка открыта, показываем картинку животного
                Integer drawableId = mRes.getIdentifier(arrPict.get(position), "drawable", mContext.getPackageName());
                view.setImageResource(drawableId);
                break;
            case CELL_CLOSE:
                // Если закрыта, показываем рубашку карты (ресурс "close")
                Integer closeId = mRes.getIdentifier("close", "drawable", mContext.getPackageName());
                view.setImageResource(closeId != 0 ? closeId : android.R.drawable.ic_menu_help);
                break;
            default:
                // Если ячейка "удалена" (пара найдена), делаем её прозрачной
                Integer noneId = mRes.getIdentifier("none", "drawable", mContext.getPackageName());
                view.setImageResource(noneId != 0 ? noneId : android.R.color.transparent);
        }

        return view;
    }

    /**
     * Проверяет открытые ячейки. Если открыты две разные — закрывает их.
     * Если одинаковые — помечает как удаленные.
     */
    public void checkOpenCells() {
        int first = arrStatus.indexOf(Status.CELL_OPEN);
        int second = arrStatus.lastIndexOf(Status.CELL_OPEN);
        
        // Если открыто меньше двух ячеек, ничего не делаем
        if (first == second) return;

        // Сравниваем картинки в открытых ячейках
        if (arrPict.get(first).equals(arrPict.get(second))) {
            // Если совпали — помечаем как найденную пару
            arrStatus.set(first, Status.CELL_DELETE);
            arrStatus.set(second, Status.CELL_DELETE);
        } else {
            // Если не совпали — закрываем обе
            arrStatus.set(first, Status.CELL_CLOSE);
            arrStatus.set(second, Status.CELL_CLOSE);
        }
    }

    /**
     * Открывает ячейку по указанной позиции.
     */
    public void openCell(int position) {
        if (arrStatus.get(position) != Status.CELL_DELETE) {
            arrStatus.set(position, Status.CELL_OPEN);
        }
        notifyDataSetChanged(); // Обновляем отображение сетки
    }

    /**
     * Проверяет, остались ли еще закрытые ячейки.
     * @return true, если все пары найдены.
     */
    public boolean checkGameOver() {
        // Если закрытых ячеек больше нет, игра окончена
        return arrStatus.indexOf(Status.CELL_CLOSE) < 0;
    }
}
