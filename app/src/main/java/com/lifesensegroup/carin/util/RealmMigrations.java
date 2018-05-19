package com.lifesensegroup.carin.util;

/**
 * Created by m_lif on 18/05/2018.
 */


import android.util.Log;

import io.realm.DynamicRealm;
import io.realm.Realm;
import io.realm.RealmMigration;
import io.realm.RealmObjectSchema;
import io.realm.RealmSchema;

/**
 * @author Budi Oktaviyan Suryanto (budioktaviyans@gmail.com)
 */
public class RealmMigrations implements RealmMigration {

    @Override
    public void migrate(DynamicRealm realm, long oldVersion, long newVersion) {
        final RealmSchema schema = realm.getSchema();

        if ((oldVersion == 0) && (newVersion > 0))
        {
            if (schema.contains("Logs")) {
                schema.rename("Logs", "DBLog");
                final RealmObjectSchema ldbLogSchema = schema.get("DBLog");
                ldbLogSchema.renameField("extra_info", "extraInfo");
            }
            else
            {
                if (!schema.contains("DBLog")) {
                    schema.create("DBLog")
                            .addField("type", String.class)
                            .addField("value", int.class)
                            .addField("date", String.class)
                            .addField("extraInfo", String.class);
                }
            }
        }

    }
}