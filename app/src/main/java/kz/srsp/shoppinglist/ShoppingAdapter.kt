package kz.srsp.shoppinglist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Тауарлар тізімін RecyclerView-те көрсететін адаптер. */
class ShoppingAdapter(
    private val onClick: (ShoppingItem) -> Unit,
    private val onToggle: (ShoppingItem, Boolean) -> Unit
) : ListAdapter<ShoppingItem, ShoppingAdapter.Holder>(Diff) {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val check: CheckBox = view.findViewById(R.id.checkBought)
        val emoji: TextView = view.findViewById(R.id.textEmoji)
        val name: TextView = view.findViewById(R.id.textName)
        val details: TextView = view.findViewById(R.id.textDetails)
        val total: TextView = view.findViewById(R.id.textTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_shopping, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val ctx = holder.itemView.context
        holder.emoji.text = item.category.emoji
        holder.name.text = item.name
        holder.details.text = ctx.getString(
            R.string.item_details, item.quantity, item.price.asTenge(),
            ctx.getString(item.category.titleRes)
        )
        holder.total.text = item.total.asTenge()

        // Сатып алынған тауар сызылып, бозарып көрсетіледі
        holder.name.paintFlags = if (item.bought)
            holder.name.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else holder.name.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        holder.itemView.alpha = if (item.bought) 0.55f else 1f

        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = item.bought
        holder.check.setOnCheckedChangeListener { _, checked -> onToggle(item, checked) }
        holder.itemView.setOnClickListener { onClick(item) }
    }

    private object Diff : DiffUtil.ItemCallback<ShoppingItem>() {
        override fun areItemsTheSame(a: ShoppingItem, b: ShoppingItem) = a.id == b.id
        override fun areContentsTheSame(a: ShoppingItem, b: ShoppingItem) = a == b
    }
}
