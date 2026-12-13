package com.techwithus.traveldesk;


import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

// Adapter class
public class ImageFileListAdapter extends RecyclerView.Adapter<ImageFileListAdapter.ListHolder> {

    private final List<ImagesFile> list;
    private final Context mContext;
    private final OnButtonClickListener mListener;

    public interface OnButtonClickListener {
        void onClickRowItem(ImagesFile model);
        void onClickDeleteRowItem(ImagesFile model);
        void onProgressUpdate(int percentage);
        void onError();
        void onFinish();
        void uploadStart();
    }

    public ImageFileListAdapter(Context context, List<ImagesFile> list, OnButtonClickListener mListener) {
        this.list = list;
        this.mListener = mListener;
        this.mContext = context;
    }

    @NonNull
    @Override
    public ListHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_images_list, parent, false);
        return new ListHolder(view);
    }
//    @Override
//    public void onBindViewHolder(@NonNull ListHolder holder, int position) {
//        ImagesFile file = list.get(position);
//
//        if (file.isVideo()) {
//            // Set video thumbnail
//            holder.image.setImageBitmap(ThumbnailUtils.createVideoThumbnail(file.getUri(), MediaStore.Images.Thumbnails.MINI_KIND));
//        } else {
//            // Set image
//            holder.image.setImageURI(Uri.parse(file.getUri()));
//        }
//    }

    @Override
    public void onBindViewHolder(@NonNull ListHolder holder, int position) {
        ImagesFile nmodel = list.get(position);
        if (nmodel.isAddMore()) {
            holder.image.setImageResource(R.drawable.ic_add_circle_24dp);
            holder.tv_remove.setVisibility(View.INVISIBLE);
            holder.itemView.setOnClickListener(v -> {
                if (mListener != null) mListener.onClickRowItem(nmodel);
            });
        } else {
            Glide.with(mContext)
                    .load(nmodel.getImageUri())
                    .placeholder(R.drawable.ic_twu_mark)
                    .error(R.drawable.ic_twu_mark)
                    .into(holder.image);
            holder.tv_remove.setVisibility(View.VISIBLE);
            holder.tv_remove.setOnClickListener(v -> {
                new AlertDialog.Builder(mContext)
                        .setTitle("Delete Confirmation")
                        .setMessage("Are you sure you want to delete this item?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            if (mListener != null) mListener.onClickDeleteRowItem(nmodel);
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        holder.title.setText(nmodel.isAddMore() ? nmodel.getFile_name() : String.valueOf(position));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ListHolder extends RecyclerView.ViewHolder {
        TextView title, tv_remove;
        ImageView image;

        ListHolder(View view) {
            super(view);
            title = view.findViewById(R.id.title);
            tv_remove = view.findViewById(R.id.tv_remove);
            image = view.findViewById(R.id.image);
        }
    }
}


