import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bnsp.DataPemilihModel
import com.example.bnsp.R
import com.squareup.picasso.Picasso

class DataPemilihAdapter(private val dataPemilihList: List<DataPemilihModel>) :
    RecyclerView.Adapter<DataPemilihAdapter.DataPemilihViewHolder>() {

    inner class DataPemilihViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNomorUrut: TextView = itemView.findViewById(R.id.txtNomorUrut)
        val txtNik: TextView = itemView.findViewById(R.id.txtNik)
        val txtNama: TextView = itemView.findViewById(R.id.txtNama)
        val txtNoHp: TextView = itemView.findViewById(R.id.txtNoHp)
        val txtJenisKelamin: TextView = itemView.findViewById(R.id.txtJenisKelamin)
        val txtTanggal: TextView = itemView.findViewById(R.id.txtTanggal)
        val txtAlamat: TextView = itemView.findViewById(R.id.txtAlamat)
        val imgFoto: ImageView = itemView.findViewById(R.id.imgFoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataPemilihViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_data_pemilih, parent, false)
        return DataPemilihViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: DataPemilihViewHolder, position: Int) {
        val currentItem = dataPemilihList[position]

        holder.txtNomorUrut.text = (position + 1).toString()
        holder.txtNik.text = "NIK: ${currentItem.nik}"
        holder.txtNama.text = "Nama: ${currentItem.nama}"
        holder.txtNoHp.text = "No. HP: ${currentItem.noHp}"
        holder.txtJenisKelamin.text = "Jenis Kelamin: ${currentItem.jenisKelamin}"
        holder.txtTanggal.text = "Tanggal: ${currentItem.tanggal}"
        holder.txtAlamat.text = "Alamat: ${currentItem.alamat}"

        // Periksa apakah fotoUrl tidak kosong atau null sebelum menggunakan Picasso
        if (!TextUtils.isEmpty(currentItem.fotoUrl)) {
            Picasso.get().load(currentItem.fotoUrl).into(holder.imgFoto)
        } else {
            // Foto URL kosong atau null, atur gambar default atau tindakan lain yang sesuai
            holder.imgFoto.setImageResource(R.drawable.placeholder_image)
        }
    }

    override fun getItemCount(): Int {
        return dataPemilihList.size
    }
}
