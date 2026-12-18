package com.example.lostfound;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 列表页自定义适配器：相比 SimpleAdapter，支持按类型切换徽章颜色、脱敏展示联系方式，
 * 以及每条记录独立的删除按钮。
 */
public class ItemAdapter extends BaseAdapter {

    /** 删除事件回调，由 Activity 负责弹窗确认与数据库操作 */
    public interface OnDeleteListener {
        void onDelete(LostItem item);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final OnDeleteListener deleteListener;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA);
    private List<LostItem> items = new ArrayList<>();

    public ItemAdapter(Context context, OnDeleteListener deleteListener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.deleteListener = deleteListener;
    }

    public void setItems(List<LostItem> newItems) {
        this.items = newItems == null ? new ArrayList<>() : newItems;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_row, parent, false);
            holder = new ViewHolder();
            holder.tvType = convertView.findViewById(R.id.tv_row_type);
            holder.tvTime = convertView.findViewById(R.id.tv_row_time);
            holder.tvTitle = convertView.findViewById(R.id.tv_row_title);
            holder.tvDesc = convertView.findViewById(R.id.tv_row_desc);
            holder.tvLocation = convertView.findViewById(R.id.tv_row_location);
            holder.tvContact = convertView.findViewById(R.id.tv_row_contact);
            holder.btnDelete = convertView.findViewById(R.id.btn_delete);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final LostItem item = items.get(position);
        boolean isLost = "lost".equals(item.getType());

        holder.tvType.setText(item.getTypeName());
        holder.tvType.setBackgroundResource(isLost
                ? R.drawable.bg_badge_lost : R.drawable.bg_badge_found);
        holder.tvType.setTextColor(ContextCompat.getColor(context, isLost
                ? R.color.color_lost : R.color.color_found));

        holder.tvTime.setText(timeFormat.format(new Date(item.getCreateTime())));
        holder.tvTitle.setText(item.getTitle());
        holder.tvDesc.setText(item.getDesc() == null || item.getDesc().trim().isEmpty()
                ? "暂无描述" : item.getDesc());
        holder.tvLocation.setText(String.format(Locale.CHINA, "坐标 %.4f, %.4f",
                item.getLat(), item.getLng()));
        holder.tvContact.setText("联系 " + InputValidator.maskContact(item.getContact()));
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(item);
            }
        });

        return convertView;
    }

    static class ViewHolder {
        TextView tvType;
        TextView tvTime;
        TextView tvTitle;
        TextView tvDesc;
        TextView tvLocation;
        TextView tvContact;
        ImageButton btnDelete;
    }
}
