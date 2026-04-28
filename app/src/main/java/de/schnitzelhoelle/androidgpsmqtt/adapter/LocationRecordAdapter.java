package de.schnitzelhoelle.androidgpsmqtt.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import de.schnitzelhoelle.androidgpsmqtt.R;
import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying location records in a ListView.
 * TDD: Adapter tested before UI integration.
 */
public class LocationRecordAdapter extends BaseAdapter {

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String ACCURACY_FORMAT = "±%.1fm";

    private Context context;
    private List<LocationRecord> records;

    public LocationRecordAdapter(Context context, List<LocationRecord> records) {
        this.context = context;
        this.records = records;
    }

    @Override
    public int getCount() {
        return records != null ? records.size() : 0;
    }

    @Override
    public LocationRecord getItem(int position) {
        return records != null ? records.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_location_record, parent, false);
            holder = new ViewHolder();
            holder.tvLatitude = convertView.findViewById(R.id.tvLatitude);
            holder.tvLongitude = convertView.findViewById(R.id.tvLongitude);
            holder.tvTimestamp = convertView.findViewById(R.id.tvTimestamp);
            holder.tvAccuracy = convertView.findViewById(R.id.tvAccuracy);
            holder.tvStatus = convertView.findViewById(R.id.tvStatus);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        LocationRecord record = getItem(position);
        if (record != null) {
            // Format latitude and longitude
            holder.tvLatitude.setText(String.format(Locale.US, "%.6f°N", record.getLatitude()));
            holder.tvLongitude.setText(String.format(Locale.US, "%.6f°E", record.getLongitude()));

            // Format timestamp
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            holder.tvTimestamp.setText(sdf.format(record.getTimestamp()));

            // Format accuracy
            holder.tvAccuracy.setText(String.format(Locale.US, ACCURACY_FORMAT, record.getAccuracy()));

            // Format status with color
            String statusText = getStatusText(record.getStatus());
            holder.tvStatus.setText(statusText);
            setStatusColor(holder.tvStatus, record.getStatus());
        }

        return convertView;
    }

    private String getStatusText(LocationRecord.Status status) {
        switch (status) {
            case SENT:
                return "✓ Sent";
            case PENDING:
                return "○ Pending";
            case ERROR:
                return "✗ Error";
            default:
                return "Unknown";
        }
    }

    private void setStatusColor(TextView textView, LocationRecord.Status status) {
        switch (status) {
            case SENT:
                textView.setTextColor(context.getResources().getColor(R.color.sent_color));
                break;
            case PENDING:
                textView.setTextColor(context.getResources().getColor(R.color.pending_color));
                break;
            case ERROR:
                textView.setTextColor(context.getResources().getColor(R.color.error_color));
                break;
            default:
                textView.setTextColor(context.getResources().getColor(R.color.gray));
                break;
        }
    }

    /**
     * Update the data set and refresh the list.
     */
    public void updateData(List<LocationRecord> newRecords) {
        this.records = newRecords;
        notifyDataSetChanged();
    }

    private static class ViewHolder {
        TextView tvLatitude;
        TextView tvLongitude;
        TextView tvTimestamp;
        TextView tvAccuracy;
        TextView tvStatus;
    }
}
