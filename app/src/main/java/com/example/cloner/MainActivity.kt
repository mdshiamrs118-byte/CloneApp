package com.example.cloner

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cloner.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private var userId = 0   // 0 = first virtual space; use 1,2,... for more spaces
    private val adapter = AppAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.list.layoutManager = LinearLayoutManager(this)
        b.list.adapter = adapter

        b.btnGoogle.setOnClickListener {
            lifecycleScope.launch {
                val missing = withContext(Dispatchers.IO) { CloneEngine.enableGoogleServices(this@MainActivity, userId) }
                val msg = if (missing.isEmpty()) "Google services ready. Clone Gmail/Play or open Play Store to sign in."
                          else "Not on this device: ${missing.joinToString()}"
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
                adapter.notifyDataSetChanged()
            }
        }
        b.btnSpace.setOnClickListener {
            userId = (userId + 1) % 4
            b.btnSpace.text = "Space ${userId + 1}"
            adapter.notifyDataSetChanged()
        }
        b.btnSpace.text = "Space 1"
        lifecycleScope.launch {
            val apps = withContext(Dispatchers.IO) { CloneEngine.hostApps(this@MainActivity) }
            adapter.submit(apps)
        }
    }

    inner class AppAdapter : RecyclerView.Adapter<AppAdapter.VH>() {
        private var items: List<ApplicationInfo> = emptyList()
        fun submit(l: List<ApplicationInfo>) { items = l; notifyDataSetChanged() }

        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val icon: ImageView = v.findViewById(R.id.icon)
            val name: TextView = v.findViewById(R.id.name)
            val action: Button = v.findViewById(R.id.action)
            val remove: Button = v.findViewById(R.id.remove)
        }

        override fun onCreateViewHolder(p: ViewGroup, t: Int) =
            VH(LayoutInflater.from(p.context).inflate(R.layout.item_app, p, false))

        override fun getItemCount() = items.size

        override fun onBindViewHolder(h: VH, i: Int) {
            val app = items[i]; val pm = packageManager; val pkg = app.packageName
            h.icon.setImageDrawable(pm.getApplicationIcon(app))
            h.name.text = pm.getApplicationLabel(app)
            val cloned = CloneEngine.isCloned(pkg, userId)
            h.action.text = if (cloned) "Open" else "Clone"
            h.remove.visibility = if (cloned) View.VISIBLE else View.GONE
            h.action.setOnClickListener {
                lifecycleScope.launch {
                    h.action.isEnabled = false
                    val ok = withContext(Dispatchers.IO) {
                        if (CloneEngine.isCloned(pkg, userId)) CloneEngine.launch(pkg, userId)
                        else CloneEngine.clone(pkg, userId)
                    }
                    h.action.isEnabled = true
                    if (!ok) Toast.makeText(this@MainActivity, "Failed for $pkg", Toast.LENGTH_SHORT).show()
                    notifyItemChanged(i)
                }
            }
            h.remove.setOnClickListener {
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) { CloneEngine.remove(pkg, userId) }
                    notifyItemChanged(i)
                }
            }
        }
    }
}
