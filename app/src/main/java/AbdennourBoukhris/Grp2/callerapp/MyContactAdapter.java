package AbdennourBoukhris.Grp2.callerapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MyContactAdapter extends BaseAdapter implements Filterable {
    Context context;
    private ArrayList<Contact> contactList;
    private ArrayList<Contact> contactListFull;
    public MyContactAdapter(Context con, ArrayList<Contact> data) {
        this.context = con;
        this.contactList = data;
        this.contactListFull = new ArrayList<>(data);
    }

    @Override
    public int getCount() {
        return contactList.size();
    }

    @Override
    public Object getItem(int position) {
        return contactList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.view_contact, parent, false);
            holder = new ViewHolder();
            holder.idName_vc = convertView.findViewById(R.id.idName_vc);
            holder.idPseudo_vc = convertView.findViewById(R.id.idPseudo_vc);
            holder.idNumber_vc = convertView.findViewById(R.id.idNumber_vc);

            holder.btnCall = convertView.findViewById(R.id.idPhone_vc);
            holder.btnEdit = convertView.findViewById(R.id.idEdit_vc);
            holder.btnDelete = convertView.findViewById(R.id.idDelete_vc);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Contact contact = (Contact) getItem(position);

        holder.idName_vc.setText(contact.getName());
        holder.idPseudo_vc.setText(contact.getPseudo());
        holder.idNumber_vc.setText(contact.getNumber());

        holder.btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + contact.getNumber()));
                context.startActivity(dialIntent);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(context, Add.class);



            context.startActivity(editIntent);
        });


        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Contact")
                    .setMessage("Are you sure you want to delete " + contact.getName() + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        contactList.remove(position);
                        contactListFull.remove(contact);
                        notifyDataSetChanged();
                        Toast.makeText(context, contact.getName() + " deleted.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });


        return convertView;
    }

    private static class ViewHolder {
        TextView idName_vc,idPseudo_vc,idNumber_vc;
        ImageView btnCall,btnEdit,btnDelete;

    }

    @Override
    public Filter getFilter() {
        return contactFilter;
    }

    private final Filter contactFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            ArrayList<Contact> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(contactListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Contact contact : contactListFull) {
                    if (contact.toString().toLowerCase().contains(filterPattern)) {
                        filteredList.add(contact);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            contactList.clear();
            contactList.addAll((ArrayList) results.values);
            notifyDataSetChanged();
        }
    };
}
//splach screen + Remember Me (shared refrence (cashe)) + search bar in display + edit + action_dial -> Call (permission)