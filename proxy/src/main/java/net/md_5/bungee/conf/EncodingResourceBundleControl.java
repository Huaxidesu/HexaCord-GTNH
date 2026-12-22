package net.md_5.bungee.conf;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.logging.Level;
import net.md_5.bungee.BungeeCord;

/**
 * Resource bundle control that reads .properties files using an explicit character encoding.
 */
public class EncodingResourceBundleControl extends ResourceBundle.Control
{

    private final String encoding;

    public EncodingResourceBundleControl(String encoding)
    {
        this.encoding = encoding;
    }

    public String getEncoding()
    {
        return encoding;
    }

    @Override
    public ResourceBundle newBundle(String baseName, Locale locale, String format, ClassLoader loader, boolean reload)
            throws IllegalAccessException, InstantiationException, IOException
    {
        String bundleName = toBundleName( baseName, locale );
        String resourceName = toResourceName( bundleName, "properties" );
        URL resourceURL = loader.getResource( resourceName );
        if ( resourceURL != null )
        {
            try
            {
                return new PropertyResourceBundle( new InputStreamReader( resourceURL.openStream(), encoding ) );
            } catch ( Exception ex )
            {
                BungeeCord.getInstance().getLogger().log( Level.FINE, "exception thrown during bundle initialization", ex );
            }
        }
        return super.newBundle( baseName, locale, format, loader, reload );
    }
}
