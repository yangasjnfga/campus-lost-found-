package com.example.lostfound;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

/**
 * 列表页：支持关键词搜索、类型筛选与删除记录，按发布时间倒序展示。
 */
public class ItemListActivity extends AppCompatActivity implements ItemAdapter.OnDeleteListener {

    private DBHelper dbHelper;
    private ItemAdapter adapter;
    private EditText etSearch;
    private TextView tvResultCount;
    private View emptyState;
    private ListView listView;

    private TextView tvFilterAll;
    private TextView tvFilterLost;
    private TextView tvFilterFound;

    private String keyword = "";
    private String typeFilter = null;   // null = 全部

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        dbHelper = new DBHelper(this);
        listView = findViewById(R.id.lv_items);
        etSearch = findViewById(R.id.et_search);
        tvResultCount = findViewById(R.id.tv_result_count);
        emptyState = findViewById(R.id.empty_state);

        tvFilterAll = findViewById(R.id.tv_filter_all);
        tvFilterLost = findViewById(R.id.tv_filter_lost);
        tvFilterFound = findViewById(R.id.tv_filter_found);

        adapter = new ItemAdapter(this, this);
        listView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                keyword = s.toString();
                loadData();
            }
        });

        updateFilterChips();
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从发布页返回后立即刷新，避免看到过期数据
        loadData();
    }

    private void loadData() {
        List<LostItem> items = dbHelper.query(keyword, typeFilter);
        adapter.setItems(items);
        tvResultCount.setText("共 " + items.size() + " 条记录");
        emptyState.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void updateFilterChips() {
        applyChip(tvFilterAll, typeFilter == null);
        applyChip(tvFilterLost, "lost".equals(typeFilter));
        applyChip(tvFilterFound, "found".equals(typeFilter));
    }

    private void applyChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected
                ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(this, selected
                ? R.color.color_on_primary : R.color.color_text_secondary));
    }

    public void filterAll(View view) {
        typeFilter = null;
        updateFilterChips();
        loadData();
    }

    public void filterLost(View view) {
        typeFilter = "lost";
        updateFilterChips();
        loadData();
    }

    public void filterFound(View view) {
        typeFilter = "found";
        updateFilterChips();
        loadData();
    }

    public void goBack(View view) {
        finish();
    }

    @Override
    public void onDelete(final LostItem item) {
        new AlertDialog.Builder(this)
                .setTitle("删除记录")
                .setMessage("确定删除「" + item.getTitle() + "」吗？此操作不可撤销。")
                .setPositiveButton("删除", (dialog, which) -> {
                    dbHelper.deleteById(item.getId());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
