package com.lifesensegroup.carin.view

import android.content.Context
import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import org.json.JSONArray
import org.json.JSONObject
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.sql.DriverManager.println

//interface CallBack {                   //declare an interface with the callback methods, so you can use on more than one class and just refer to the interface
//    String methodToCallBack();
//}
class WSserver : WebSocketServer {
    private var c: Context? = null
    private var StrMessage: String? = null
  //  private var mListener // listener field
  //          : OnGeekEventListener? = null
    private lateinit var mListener: (txt: String) -> Unit

    // setting the listener
    fun registerOnGeekEventListener(mListener: (txt: String)-> Unit)
    {
        this.mListener = mListener
    }
 //   fun registerOnGeekEventListener(mListener: OnGeekEventListener?) {
 //       this.mListener = mListener
 //   }

    constructor(port: Int, context: Context?) : super(InetSocketAddress(port)) {
        c = context
    }

    constructor(address: InetSocketAddress?) : super(address) {}

    fun methodToCallBack(): String? {
        println("I've been called back")
        val t = StrMessage
        StrMessage = ""
        return t
    }

    /*
    private void dispose()
    {
        disposable.dispose();
    }

    private void disposeScan()
    {
        ScanResult a = resultsAdapter.getItemAtPosition(1);
        bleDevice = a.getBleDevice();
        String macadrs = bleDevice.getMacAddress();
        broadcast(macadrs);
        scanDisposable.dispose();
    }
*/
    override fun onOpen(conn: WebSocket, handshake: ClientHandshake) {
      //  conn.send("Welcome to the server!") //This method sends a message to the new client
      //  broadcast("new connection: " + handshake.resourceDescriptor) //This method sends a message to all clients connected
        println(conn.remoteSocketAddress.address.hostAddress + " entered the room!")
        // check if listener is registered.

        var message: String;
        val jsonObject = JSONObject()

        jsonObject.put("text", "connection")  // make type:action  text:connection
        message = jsonObject.toString()

        if (this::mListener.isInitialized) {
            mListener(message);
        }

    }

    override fun onClose(conn: WebSocket, code: Int, reason: String, remote: Boolean) {
     //   broadcast("$conn has left the room!")
        println("$conn has left the room!")
    }

    override fun onMessage(conn: WebSocket, message: String) {
      //  broadcast(message)
        println("$conn: $message")
        StrMessage = message

        if (this::mListener.isInitialized) {
            mListener(message);
        }
    }

    override fun onMessage(conn: WebSocket, message: ByteBuffer) {
      //  broadcast(message.array())
        println("$conn: $message")
    }

    override fun onError(conn: WebSocket, ex: Exception) {
        ex.printStackTrace()
        println("On error call in websocket")
        if (conn != null) { // some errors like port binding failed may not be assignable to a specific websocket
        }
    }

    override fun onStart() {
        println("Server started!")
        // rxBleClient = SampleApplication.getRxBleClient( c );
    }
}