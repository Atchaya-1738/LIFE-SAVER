package com.example.lifesaver;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.DonorViewHolder> {

    private List<Donor> donorList;

    public DonorAdapter(List<Donor> donorList) {
        this.donorList = donorList;
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donor, parent, false);
        return new DonorViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder holder, int position) {
        Donor d = donorList.get(position);
        holder.tvName.setText(d.getName() != null ? d.getName() : "Unknown");
        holder.tvBloodType.setText("Blood: " + (d.getBloodType() != null ? d.getBloodType() : "-"));
        holder.tvPhone.setText("Phone: " + (d.getPhone() != null ? d.getPhone() : "-"));
        holder.tvLocation.setText("Location: " + (d.getLocation() != null ? d.getLocation() : "-"));

        // Click phone → open dialer
        holder.tvPhone.setOnClickListener(v -> {
            String phone = d.getPhone();
            if (phone != null && !phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                v.getContext().startActivity(intent);
            }
        });

        // Click location → open google maps
        holder.tvLocation.setOnClickListener(v -> {
            String loc = d.getLocation();
            if (loc != null && !loc.isEmpty()) {
                // Expecting "lat, lon" or a plain address; we try to form a geo: uri.
                Uri uri;
                if (loc.contains(",")) {
                    // treat as lat,long
                    uri = Uri.parse("geo:" + loc.trim() + "?q=" + Uri.encode(loc.trim()));
                } else {
                    // treat as address string
                    uri = Uri.parse("geo:0,0?q=" + Uri.encode(loc.trim()));
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.setPackage("com.google.android.apps.maps"); // prefer Maps app
                if (intent.resolveActivity(v.getContext().getPackageManager()) == null) {
                    // fallback to generic view
                    intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(loc.trim())));
                }
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return donorList != null ? donorList.size() : 0;
    }

    public void updateList(List<Donor> newList) {
        this.donorList = newList;
        notifyDataSetChanged();
    }

    static class DonorViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvBloodType, tvPhone, tvLocation;
        DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvBloodType = itemView.findViewById(R.id.tvBloodType);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvLocation = itemView.findViewById(R.id.tvLocation);
        }
    }
}
