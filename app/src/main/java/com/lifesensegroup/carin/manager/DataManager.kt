package com.lifesensegroup.carin.manager

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.AsyncTask
import android.support.v4.app.ActivityCompat
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.model.DataTransfer
import com.lifesensegroup.carin.model.Logs
import io.realm.Realm
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.StringEntity
import org.apache.http.impl.client.DefaultHttpClient
import org.apache.http.message.BasicHeader
import org.apache.http.protocol.HTTP
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import javax.net.ssl.*
import java.net.URI

class DataManager(context: Context) {

    private var realm: Realm? = null
    private var dataTransferList: ArrayList<DataTransfer>? = null
    private lateinit var context: Context
    private var newLogs: String? = null

    fun DataManager(context: Context) {
        this.context = context
        dataSendCheck()
    }

    companion object {
        @Throws(IOException::class)
        private fun convertInputStreamToString(inputStream: InputStream): String {
            val bufferedReader = BufferedReader(InputStreamReader(inputStream))
            var line = bufferedReader.readLine()
            var result = ""
            while (line != null){
                result += line
                line = bufferedReader.readLine()
            }
            inputStream.close()
            return result
        }
    }

    private fun dataSendCheck() {
        realm = Realm.getInstance(context)
        dataTransferList = ArrayList(realm!!.where(DataTransfer::class.java).findAll())

        if (dataTransferList!!.isEmpty()) {
            insertDate()
        } else {

            if (finishedTerm()) {
                sendJson()
            }
        }
    }

    private fun insertDate() {

        val currentTime = Calendar.getInstance().time
        val dataTransfer = DataTransfer()
        dataTransfer.setDate(MDLManager.getInstance().getDate2(currentTime))
        val newLogs = getLogsData().toString()
        dataTransfer.setLogs(newLogs)

        realm!!.beginTransaction()
        realm!!.copyToRealm(dataTransfer)
        realm!!.commitTransaction()
    }

    private fun sortAndReturnLast(): DataTransfer {
        Collections.sort<DataTransfer>(dataTransferList!!, object : Comparator<DataTransfer> {
            internal var df: DateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm")

            override fun compare(o1: DataTransfer, o2: DataTransfer): Int {
                try {
                    return df.parse(o1.getDate()).compareTo(df.parse(o2.getDate()))
                } catch (e: ParseException) {
                    throw IllegalArgumentException(e)
                }

            }
        })
        return dataTransferList!![dataTransferList!!.size - 1]
    }

    private fun finishedTerm(): Boolean {
        val lastDateString = sortAndReturnLast()
        try {
            val lastDate = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH).parse(lastDateString.getDate())
            val currentDate = Calendar.getInstance().time
            val interval = currentDate.time - lastDate.time
            val days = (interval / (1000 * 60 * 60 * 24)).toFloat()
            if (days <= 7) {
                newLogs = getLogsData().toString()

                if (!lastDateString.getLogs().equals(newLogs, true)){
                    insertDate()
                    return true
                }
            } else {
                realm!!.beginTransaction()
                realm!!.commitTransaction()
                realm!!.close()
            }

        } catch (e: ParseException) {
            e.printStackTrace()
        }

        return false
    }

    private fun trustAllCertificates() {
        try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun getAcceptedIssuers(): Array<X509Certificate> {
                    return arrayOf()
                }

                override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) {}
            })
            val sc = SSLContext.getInstance("SSL")
            sc.init(null, trustAllCerts, SecureRandom())
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.socketFactory)
            HttpsURLConnection.setDefaultHostnameVerifier { arg0, arg1 -> true }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun sendJson() {
        val jsonObject = JSONObject()
        try {
            jsonObject.put("userId", getUUID())
            jsonObject.put("person", getUserData())
            jsonObject.put("system", getSystemData())
            jsonObject.put("logs", getLogsData())

            trustAllCertificates()
            HttpAsyncTask(context).execute("https://34.246.164.227/api/v1/logs", jsonObject.toString())
            Log.i("sehaenviadoooooo", "sehaenviado")

        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    private class HttpAsyncTask(context: Context) : AsyncTask<String, Void, String>() {

        val context = context

        override fun doInBackground(vararg params: String): String {
            var inputStream: InputStream? = null
            var result = ""
            try {
                val httpclient = DefaultHttpClient()
                val httpPost = HttpPost(params[0])

                Log.i("jsonInit", params[1])

                val se = StringEntity(params[1])
                se.setContentType(BasicHeader(HTTP.CONTENT_TYPE, "application/json"))
                httpPost.setEntity(se)

                httpPost.setHeader("Accept", "application/json")
                httpPost.setHeader("Content-type", "application/json")
                httpPost.setHeader("Authorization", "Basic YXBpQGxpZmVzZW5zZS1ncm91cC5jb206Y0ByaW5Jc09uVGhlQ2xvdWQk")

                val httpResponse = httpclient.execute(httpPost)

                inputStream = httpResponse.getEntity().getContent()
                if (inputStream != null) {
                    result = convertInputStreamToString(inputStream)
                } else
                    result = "{\"status\":\"error\",\"data \":\"Couldn't convert response to string\"}"

            } catch (e: Exception) {
                Log.d("InputStream error", e.localizedMessage)
            }

            return result
        }

        override fun onPostExecute(response: String) {
            Log.d("Server response", response)
            try {
                val jsonArray = JSONObject(response)
                if (jsonArray.has("status") && jsonArray.getString("status") == "success") {
                    Toast.makeText(context, "Log sended successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Error sending logs", Toast.LENGTH_SHORT).show()
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            }

        }
    }

    private fun getLogsData(): JSONArray {
        val realm = Realm.getInstance(context)
        Log.i("contexto", realm.toString())
        val logs = ArrayList(realm.where(Logs::class.java).findAll())
        Log.i("loslogs", logs.toString())
        val jsonArray = JSONArray()
        for (i in logs.indices) {
            try {
                val jsonObject = JSONObject()
                jsonObject.put("type", logs.get(i).type)
                jsonObject.put("value", logs.get(i).value)
                jsonObject.put("date", logs.get(i).date)
                jsonObject.put("extra_info", logs.get(i).extraInfo)

                jsonArray.put(jsonObject)
            } catch (e: JSONException) {
                Log.d("getLogsData", "ERROR" + logs.size)
                e.printStackTrace()
            }

        }
        return jsonArray
    }

    private fun getUserData(): JSONObject {
        val jsonObject = JSONObject()
        try {
            jsonObject.put("email", "test11@test.com")
            jsonObject.put("name", "testName")
            jsonObject.put("surname", "testSurname")
            jsonObject.put("country", "testCountry")
            jsonObject.put("age", 18)
            jsonObject.put("weight", 70)
            jsonObject.put("length", 186)
            jsonObject.put("children", 2)
            jsonObject.put("urine_loss_period", "2")
            jsonObject.put("life_impact", "3")
        } catch (e: JSONException) {
            e.printStackTrace()
        }

        return jsonObject
    }

    private fun getSystemData(): JSONObject {
        val versionName = BuildConfig.VERSION_NAME
        val versionCode = BuildConfig.VERSION_CODE
        val jsonObject = JSONObject()
        try {
            jsonObject.put("app_version_code", versionCode)
            jsonObject.put("app_version_name", "android_$versionName")
            jsonObject.put("sensor_fw_version", 0)
        } catch (e: JSONException) {
            e.printStackTrace()
        }

        return jsonObject
    }

    private fun getUUID(): String {
        var uuid = ""
        val tManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            return ""
        }
        if (tManager != null) {
            // TODO get the id when solved read_phone_state permission problem
            //uuid = tManager.deviceId
        }
        return uuid
    }
}