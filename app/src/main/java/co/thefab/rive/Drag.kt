package co.thefab.rive

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.doOnAttach
import androidx.lifecycle.lifecycleScope
import app.rive.runtime.kotlin.core.ViewModelInstance
import app.rive.runtime.kotlin.core.ViewModelProperty
import co.thefab.rive.databinding.DragBinding
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class Drag : AppCompatActivity() {

    private lateinit var binding: DragBinding
    private lateinit var viewModel: ViewModelInstance

    private var x: Float = 200f
    private var y: Float = 200f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadData()

        inflate()

        setupRive()
    }

    private fun loadData() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        x = prefs.getFloat(POS_X_KEY, x)
        y = prefs.getFloat(POS_Y_KEY, y)
        Log.v("TEST", "position loaded: $x, $y")
    }

    private fun inflate() {
        binding = DragBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    private fun setupRive() {
        binding.riveView.doOnAttach {
            viewModel = binding.riveView.controller.stateMachines.first().viewModelInstance!!
            Log.v(
                "TEST",
                "position in vm: ${viewModel.getNumberProperty(POS_X_KEY).value}, ${
                    viewModel.getNumberProperty(POS_Y_KEY).value
                }"
            )
            Log.v("TEST", "position in prefs: $x, $y")
            viewModel.getNumberProperty(POS_X_KEY).value = x
            viewModel.getNumberProperty(POS_Y_KEY).value = y
            viewModel.getBooleanProperty(DRAG_KEY).collect { isDragging ->
                if (!isDragging) {
                    savePosition()
                }
            }
            viewModel.getNumberProperty(POS_X_KEY).collect { newX ->
                x = newX
            }
            viewModel.getNumberProperty(POS_Y_KEY).collect { newY ->
                y = newY
            }
        }
    }

    private fun <T> ViewModelProperty<T>.collect(block: suspend (T) -> Unit) {
        lifecycleScope.launch {
            this@collect.valueFlow.drop(1).collect(block)
        }
    }


    private fun savePosition() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        prefs.edit {
            putFloat(POS_X_KEY, x)
            putFloat(POS_Y_KEY, y)

            Log.v("TEST", "position saved: $x, $y")
        }
    }

    companion object {
        const val PREFS_NAME = "pos_prefs"
        const val POS_X_KEY = "pos x"
        const val POS_Y_KEY = "pos y"
        const val DRAG_KEY = "dragging"
    }
}
