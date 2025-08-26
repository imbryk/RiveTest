package co.thefab.rive

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.doOnAttach
import app.rive.runtime.kotlin.RiveAnimationView
import app.rive.runtime.kotlin.core.ViewModelInstance
import co.thefab.rive.databinding.MainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: MainBinding

    private var counter: Int = 0
    private val viewModels: MutableSet<ViewModelInstance> = mutableSetOf()
    private val rives: MutableSet<RiveAnimationView> = mutableSetOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadData()

        inflate()

        setupRives()
    }

    private fun setupRives() {
        binding.riveXmlAnimated.setRiveResource(
            R.raw.vm_update_test,
            autoBind = true
        )
        setupRive(binding.riveXmlAnimated)
        binding.riveXmlNoAnim.setRiveResource(
            R.raw.vm_update_test_no_anim,
            autoBind = true
        )
        setupRive(binding.riveXmlNoAnim)

        val builderAnimatedContainer = binding.riveBuilderAnimatedContainer
        val riveFromBuilderAnimatedView = RiveAnimationView.Builder(this)
            .setResource(R.raw.vm_update_test)
            .setAutoBind(true)
            .build()
        setupRive(riveFromBuilderAnimatedView)
        builderAnimatedContainer.addView(riveFromBuilderAnimatedView)

        val builderNoAnimContainer = binding.riveBuilderNoAnimContainer
        val riveFromBuilderNoAnimView = RiveAnimationView.Builder(this)
            .setResource(R.raw.vm_update_test_no_anim)
            .setAutoBind(true)
            .build()
        setupRive(riveFromBuilderNoAnimView)
        builderNoAnimContainer.addView(riveFromBuilderNoAnimView)
    }

    private fun setupRive(view: RiveAnimationView) {
        view.doOnAttach {
            val vm = view.controller.stateMachines.first().viewModelInstance!!
            vm.getNumberProperty("stars count").value = counter.toFloat()
            viewModels.add(vm)
        }
        rives.add(view)

    }

    private fun inflate() {
        binding = MainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnIncrease.setOnClickListener { increase() }
        binding.btnDecrease.setOnClickListener { decrease() }
        updateCounterText()
    }

    private fun loadData() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        counter = prefs.getInt(COUNTER_KEY, 0)
    }

    private fun decrease() {
        counter--
        updateCounterText()
        saveCounter()
        updateRivesCounter()
    }

    private fun increase() {
        counter++
        updateCounterText()
        saveCounter()
        updateRivesCounter()
    }

    private fun updateRivesCounter() {
        viewModels.forEach { vm ->
            vm.getNumberProperty("stars count").value = counter.toFloat()
        }
//        rives.forEach { it.play() } // this forces "refresh of the binding"
    }

    private fun updateCounterText() {
        binding.counterText.text = counter.toString()
    }

    private fun saveCounter() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        prefs.edit { putInt(COUNTER_KEY, counter) }
    }

    companion object {
        const val PREFS_NAME = "counter_prefs"
        const val COUNTER_KEY = "counter"
    }
}
