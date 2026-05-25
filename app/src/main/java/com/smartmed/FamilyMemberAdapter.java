package com.smartmed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FamilyMemberAdapter extends RecyclerView.Adapter<FamilyMemberAdapter.FamilyViewHolder> {

    private List<FamilyMember> familyList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(FamilyMember member);
    }

    public FamilyMemberAdapter(List<FamilyMember> familyList, OnItemClickListener listener) {
        this.familyList = familyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FamilyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_family_member, parent, false);
        return new FamilyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FamilyViewHolder holder, int position) {
        FamilyMember member = familyList.get(position);
        holder.tvMemberName.setText(member.getName());
        holder.tvMemberRelation.setText(member.getRelation());

        holder.itemView.setOnClickListener(v -> listener.onItemClick(member));
    }

    @Override
    public int getItemCount() {
        return familyList.size();
    }

    public static class FamilyViewHolder extends RecyclerView.ViewHolder {
        TextView tvMemberName, tvMemberRelation;

        public FamilyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMemberName = itemView.findViewById(R.id.tvMemberName);
            tvMemberRelation = itemView.findViewById(R.id.tvMemberRelation);
        }
    }
}
