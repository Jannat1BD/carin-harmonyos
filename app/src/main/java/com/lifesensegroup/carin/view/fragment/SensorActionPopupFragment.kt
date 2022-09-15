package com.lifesensegroup.carin.view.fragment

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.SensorAction
import com.lifesensegroup.carin.model.Appl
import kotlinx.android.synthetic.main.fragment_sensor_action_popup.*
import kotlinx.android.synthetic.main.fragment_sensor_action_popup.view.*

interface SensorActionPopup {
    fun setText(text: String)
}

class SensorActionPopupFragment(private val action: SensorAction, private val actionName: String): DialogFragment(), SensorActionPopup {

    companion object {
        const val BLINK_TAG = "fragment_sensor_blink_popup"
        const val PAIR_TAG = "fragment_sensor_pair_popup"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, R.style.PopupLightDarkOutsideNoTouchOutside)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_sensor_action_popup, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.tvActionName.text = actionName
    }

    override fun setText(text: String) {
        tvActionName?.text = text
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        when (action) {
            SensorAction.BLINK -> LocalBroadcastManager.getInstance(Appl.context()).sendBroadcast(Intent(Broadcast.BLINKING_ABORTED.name))
            SensorAction.PAIR -> LocalBroadcastManager.getInstance(Appl.context()).sendBroadcast(Intent(Broadcast.PAIRING_ABORTED.name))
        }
    }
}