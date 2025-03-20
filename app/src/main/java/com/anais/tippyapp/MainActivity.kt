package com.anais.tippyapp



import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.vectordrawable.graphics.drawable.ArgbEvaluator
import com.anais.tippyapp.databinding.ActivityMainBinding

private const val TAG ="MainActivity"
private const val INITIAL_TIP_PERCENT = 15


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var tvTipDescription: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        tvTipDescription = findViewById(R.id.tvTipDescription)

        binding.seekBarTip.progress = INITIAL_TIP_PERCENT
        binding.tvTipPercentLabel.text = "$INITIAL_TIP_PERCENT"

        updateTipDescription(INITIAL_TIP_PERCENT)

        binding.seekBarTip.setOnSeekBarChangeListener(object: OnSeekBarChangeListener{
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                Log.i(TAG,"onProgressChanged: $progress")
                binding.tvTipPercentLabel.text = "$progress%"
                computeTipAndTotal()
                updateTipDescription(progress)
            }



            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.etBaseAmount.addTextChangedListener(object: TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                Log.i(TAG,"afterTextChanged: $s")
                computeTipAndTotal()
            }
        })
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun computeTipAndTotal() {
        if (binding.etBaseAmount.text.isEmpty()){
            binding.tvTipAmount.text = ""
            binding.tvTotalAmount.text= ""
            return
        }
        //on veut obtenir la valeur de etBaseamount et seekBarTip
        var seekBar = binding.seekBarTip.progress
        var etBaseAmount = binding.etBaseAmount.text.toString().toDouble()

        //Calculer le pourboire et le total
        val tip = etBaseAmount * seekBar / 100

        var total = etBaseAmount + tip
        //Mettre à jour le UI(tvTipAmount et tvTotalAmount)
        binding.tvTipAmount.text = "%.2f".format(tip)
        binding.tvTotalAmount.text= "%.2f".format(total)
    }

    private fun updateTipDescription(tipPercent: Int){
        val tipDescription = when (tipPercent){
            in 0..9 ->"Poor"
            in 10..4->"Acceptable"
            in 15..19->"Good"
            in 20..24->"Great"
            else ->"Amazing"
        }
        tvTipDescription.text = tipDescription
//        //Mise à jour de la couleur en fonction du pourcentage affiché(tipPercent)
        val color = ArgbEvaluator().evaluate(
            tipPercent.toFloat() / binding.seekBarTip.max,
            ContextCompat.getColor(this, R.color.color_worst_tip),
            ContextCompat.getColor(this, R.color.color_best_tip)
        )as Int

        tvTipDescription.setTextColor(color)
    }
}