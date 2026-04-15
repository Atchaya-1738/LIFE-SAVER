package com.example.lifesaver;

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.ViewHolder> {

    private ArrayList<BloodRequest> list;

    public BloodRequestAdapter(ArrayList<BloodRequest> list) {
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blood_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        BloodRequest request = list.get(position);
        holder.name.setText(request.getName());
        holder.bloodGroup.setText("Blood Group: " + request.getBloodGroup());
        holder.phone.setText("Phone: " + request.getPhone());
        holder.location.setText("Location: " + request.getLocation());
        holder.message.setText("Message: " + request.getMessage());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, bloodGroup, phone, location, message;

        public ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtName);
            bloodGroup = itemView.findViewById(R.id.txtBloodGroup);
            phone = itemView.findViewById(R.id.txtPhone);
            location = itemView.findViewById(R.id.txtLocation);
            message = itemView.findViewById(R.id.txtMessage);
        }
    }
}
