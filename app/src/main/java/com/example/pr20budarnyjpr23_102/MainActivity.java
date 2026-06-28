package com.example.pr20budarnyjpr23_102;

import android.os.Bundle;
import android.app.Activity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.Toast;

/**
 * Главный экран приложения, управляющий игровым процессом.
 */
public class MainActivity extends Activity {

    private GridView mGrid; // Сетка для отображения элементов
    private GridAdapter mAdapter; // Адаптер для управления данными сетки

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация GridView и настройка его параметров
        mGrid = findViewById(R.id.field);
        mGrid.setNumColumns(6); // Устанавливаем количество столбцов
        mGrid.setEnabled(true); // Включаем взаимодействие с сеткой

        // Создание и установка адаптера (6x6 ячеек)
        mAdapter = new GridAdapter(this, 6, 6);
        mGrid.setAdapter(mAdapter);

        // Обрабатываем нажатие на ячейку сетки
        mGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
                // Перед открытием новой ячейки проверяем уже открытые
                mAdapter.checkOpenCells();
                // Открываем выбранную ячейку
                mAdapter.openCell(position);

                // Проверяем, завершена ли игра (все ли пары найдены)
                if (mAdapter.checkGameOver()) {
                    Toast.makeText(getApplicationContext(), "Игра закончена", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
