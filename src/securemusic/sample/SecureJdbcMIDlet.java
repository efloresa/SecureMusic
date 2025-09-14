/*
 * Copyright 2008 Sun Microsystems, Inc. All rights reserved
 *
 * Use is subject to license terms.
 */
package securemusic.sample;

import com.sun.mep.client.api.*;
import com.sun.jerseyme.api.client.Client;
import com.sun.jerseyme.api.client.WebResource;

import com.synchronica.commons.date.DateStringParser;
import com.synchronica.commons.date.Iso8601Converter;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.Vector;
import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import org.netbeans.microedition.lcdui.SplashScreen;
import org.netbeans.microedition.lcdui.WaitScreen;
import org.netbeans.microedition.util.SimpleCancellableTask;

/**
 * JDBC POC Client - Music album browser
 * 
 * @author ryan.shoemaker@sun.com
 */
public class SecureJdbcMIDlet extends MIDlet implements CommandListener {

    private SyncManager syncMgr;
    private BusinessObjectStorage boStorage;
    private SecurityManager securityMgr;
    private String selectedAlbum;
    private long startTime;
    private boolean midletPaused = false;

    //<editor-fold defaultstate="collapsed" desc=" Generated Fields ">//GEN-BEGIN:|fields|0|
    private Command exitCommand;
    private Command okCommand5;
    private Command syncCommand;
    private Command backToMainCommand;
    private Command newAlbumCommand;
    private Command okCommand;
    private Command albumsCommand;
    private Command backToAlbumsCommand;
    private Command deleteAlbumCommand;
    private Command okCommand1;
    private Command editAlbumCommand;
    private Command okCommand3;
    private Command okCommand4;
    private Command exitCommand2;
    private Command okCommand7;
    private Command exitCommand3;
    private Command okCommand2;
    private Command exitCommand4;
    private Command reportCommand;
    private Form mainForm;
    private TextField userName;
    private TextField syncServer;
    private TextField password;
    private ChoiceGroup syncType;
    private Form reportForm;
    private ImageItem imageItem;
    private List albumsForm;
    private Form editAlbumForm;
    private TextField nameField;
    private TextField ratingField;
    private TextField artistField;
    private TextField dateField;
    private SplashScreen splashScreen;
    private WaitScreen waitScreen;
    private Alert successAlert;
    private Gauge indicator;
    private Alert failureAlert;
    private Form albumDetailsForm;
    private Form resultsForm;
    private Form firstLoginForm;
    private TextField initialPinField;
    private TextField secretField;
    private StringItem instructionsItem;
    private Spacer spacer;
    private Form authForm;
    private StringItem stringItem;
    private Spacer spacer1;
    private TextField pinField;
    private WaitScreen validatingPinScreen;
    private Form invalidPinForm;
    private StringItem stringItem1;
    private Form dataFadeForm;
    private StringItem stringItem9;
    private Alert lockOutAlert;
    private Alert setCredentialsAlert;
    private Ticker mainFormTicker;
    private Ticker editAlbumTicker;
    private Image dukeImage;
    private Image waitImage;
    private SimpleCancellableTask synchronizeTask;
    private SimpleCancellableTask validatePinTask;
    //</editor-fold>//GEN-END:|fields|0|
    private String syncError;

    /**
     * The HelloMIDlet constructor.
     */
    public SecureJdbcMIDlet() {
    }

    void reportError(String message, Displayable caller) {
        // TODO: display in UI
        System.err.println(message);
    }

    //<editor-fold defaultstate="collapsed" desc=" Generated Methods ">//GEN-BEGIN:|methods|0|
    //</editor-fold>//GEN-END:|methods|0|

    //<editor-fold defaultstate="collapsed" desc=" Generated Method: initialize ">//GEN-BEGIN:|0-initialize|0|0-preInitialize
    /**
     * Initilizes the application.
     * It is called only once when the MIDlet is started. The method is called before the <code>startMIDlet</code> method.
     */
    private void initialize() {//GEN-END:|0-initialize|0|0-preInitialize
        Thread t = new Thread(new Runnable() {

            public void run() {
                securityMgr = new DefaultSecurityManager("musicdb");
//                securityMgr.setMaxQuietPeriod(1000 * 60 * 10); // 10 min
                securityMgr.setMaxValidationAttempts(3);
                syncMgr = new SyncManager(".alb", securityMgr);
                syncMgr.enableLogging(true);
                boStorage = syncMgr.getBusinessObjectStorage();
            }
        });
        t.run();
    // write pre-initialize user code here
//GEN-LINE:|0-initialize|1|0-postInitialize
    // write post-initialize user code here
    }//GEN-BEGIN:|0-initialize|2|
    //</editor-fold>//GEN-END:|0-initialize|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Method: startMIDlet ">//GEN-BEGIN:|3-startMIDlet|0|3-preAction
    /**
     * Performs an action assigned to the Mobile Device - MIDlet Started point.
     */
    public void startMIDlet() {//GEN-END:|3-startMIDlet|0|3-preAction
        // write pre-action user code here
        switchDisplayable(null, getSplashScreen());//GEN-LINE:|3-startMIDlet|1|3-postAction
    // write post-action user code here
    }//GEN-BEGIN:|3-startMIDlet|2|
    //</editor-fold>//GEN-END:|3-startMIDlet|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Method: resumeMIDlet ">//GEN-BEGIN:|4-resumeMIDlet|0|4-preAction
    /**
     * Performs an action assigned to the Mobile Device - MIDlet Resumed point.
     */
    public void resumeMIDlet() {//GEN-END:|4-resumeMIDlet|0|4-preAction
        // write pre-action user code here
//GEN-LINE:|4-resumeMIDlet|1|4-postAction
        // write post-action user code here
    }//GEN-BEGIN:|4-resumeMIDlet|2|
    //</editor-fold>//GEN-END:|4-resumeMIDlet|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Method: switchDisplayable ">//GEN-BEGIN:|5-switchDisplayable|0|5-preSwitch
    /**
     * Switches a current displayable in a display. The <code>display</code> instance is taken from <code>getDisplay</code> method. This method is used by all actions in the design for switching displayable.
     * @param alert the Alert which is temporarily set to the display; if <code>null</code>, then <code>nextDisplayable</code> is set immediately
     * @param nextDisplayable the Displayable to be set
     */
    public void switchDisplayable(Alert alert, Displayable nextDisplayable) {//GEN-END:|5-switchDisplayable|0|5-preSwitch
        // write pre-switch user code here
        if (nextDisplayable == getAlbumsForm()) {
            try {
                System.err.println("Reloading album list:");
                List l = (List) nextDisplayable;
                l.deleteAll();
                Vector v = boStorage.listBusinessObjectNames();
                for (int i = 0; i < v.size(); i++) {
                    final String name = (String) v.elementAt(i);
                    System.err.println("\t" + name);
                    l.append(name, null);
                }
            } catch (IOException ex) {
                System.err.println("midlet.switchDisplayable");
                ex.printStackTrace();
            }
        }
        Display display = getDisplay();//GEN-BEGIN:|5-switchDisplayable|1|5-postSwitch
        if (alert == null) {
            display.setCurrent(nextDisplayable);
        } else {
            display.setCurrent(alert, nextDisplayable);
        }//GEN-END:|5-switchDisplayable|1|5-postSwitch
    // write post-switch user code here
    }//GEN-BEGIN:|5-switchDisplayable|2|
    //</editor-fold>//GEN-END:|5-switchDisplayable|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Method: commandAction for Displayables ">//GEN-BEGIN:|7-commandAction|0|7-preCommandAction
    /**
     * Called by a system to indicated that a command has been invoked on a particular displayable.
     * @param command the Command that was invoked
     * @param displayable the Displayable where the command was invoked
     */
    public void commandAction(Command command, Displayable displayable) {//GEN-END:|7-commandAction|0|7-preCommandAction
        // write pre-action user code here
        if (displayable == albumDetailsForm) {//GEN-BEGIN:|7-commandAction|1|110-preAction
            if (command == backToAlbumsCommand) {//GEN-END:|7-commandAction|1|110-preAction
                // write pre-action user code here
                switchDisplayable(null, getAlbumsForm());//GEN-LINE:|7-commandAction|2|110-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|3|35-preAction
        } else if (displayable == albumsForm) {
            if (command == List.SELECT_COMMAND) {//GEN-END:|7-commandAction|3|35-preAction
                // write pre-action user code here
                albumsFormAction();//GEN-LINE:|7-commandAction|4|35-postAction
                // write post-action user code here
                try {
                    selectedAlbum = getAlbumsForm().getString(getAlbumsForm().getSelectedIndex());
                    System.err.println("Displaying: " + selectedAlbum);
                    Album a = new Album(selectedAlbum.substring(0, selectedAlbum.length() - 4));
                    boStorage.readBusinessObject(a);

                    final Form f = getAlbumDetailsForm();
                    f.deleteAll();
                    Date d = a.getDatePublished();
                    String dateStr;
                    if (d != null) {
                        dateStr = Album.getSimplifiedDate(d);
                    } else {
                        dateStr = "";
                    }
                    f.append(new StringItem("Album Name:", a.getName()));
                    f.append(new StringItem("Artist:", a.getArtist()));
                    f.append(new StringItem("Pubished:", dateStr));
                    f.append(new StringItem("Rating:", String.valueOf(a.getRating())));
                    switchDisplayable(null, f);
                } catch (IOException e) {
                    System.err.println("midlet album select command");
                    e.printStackTrace();
                }
            } else if (command == backToMainCommand) {//GEN-LINE:|7-commandAction|5|41-preAction
                // write pre-action user code here
                switchDisplayable(null, getMainForm());//GEN-LINE:|7-commandAction|6|41-postAction
            // write post-action user code here
            } else if (command == deleteAlbumCommand) {//GEN-LINE:|7-commandAction|7|120-preAction
                // write pre-action user code here
                try {
                    selectedAlbum = getAlbumsForm().getString(getAlbumsForm().getSelectedIndex());
                    System.err.println("Deleting: " + selectedAlbum);
                    boStorage.deleteBusinessObject(selectedAlbum);
                } catch (IOException e) {
                    System.err.println("midlet delete album command");
                    e.printStackTrace();
                }
                switchDisplayable(null, getAlbumsForm());//GEN-LINE:|7-commandAction|8|120-postAction
            // write post-action user code here
            } else if (command == editAlbumCommand) {//GEN-LINE:|7-commandAction|9|129-preAction
                // write pre-action user code here
                try {
                    selectedAlbum = getAlbumsForm().getString(getAlbumsForm().getSelectedIndex());
                    System.err.println("Editing: " + selectedAlbum);
                    Album a = new Album(selectedAlbum.substring(0, selectedAlbum.length() - 4));
                    boStorage.readBusinessObject(a);
                    getNameField().setString(a.getName());
                    getNameField().setConstraints(TextField.UNEDITABLE);
                    getArtistField().setString(a.getArtist());
                    getDateField().setString(Album.getSimplifiedDate(a.getDatePublished()));
                    getRatingField().setString(String.valueOf(a.getRating()));
                } catch (IOException e) {
                    System.err.println("midlet edit album command");
                    e.printStackTrace();

                }
                switchDisplayable(null, getEditAlbumForm());//GEN-LINE:|7-commandAction|10|129-postAction
            // write post-action user code here
            } else if (command == newAlbumCommand) {//GEN-LINE:|7-commandAction|11|60-preAction
                // write pre-action user code here
                getNameField().setConstraints(TextField.ANY);
                getNameField().setString(null);
                getArtistField().setString(null);
                getDateField().setString(null);
                getRatingField().setString(null);
                switchDisplayable(null, getEditAlbumForm());//GEN-LINE:|7-commandAction|12|60-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|13|191-preAction
        } else if (displayable == authForm) {
            if (command == exitCommand2) {//GEN-END:|7-commandAction|13|191-preAction
                // write pre-action user code here
                exitMIDlet();//GEN-LINE:|7-commandAction|14|191-postAction
            // write post-action user code here
            } else if (command == okCommand4) {//GEN-LINE:|7-commandAction|15|151-preAction
                // write pre-action user code here
                switchDisplayable(null, getValidatingPinScreen());//GEN-LINE:|7-commandAction|16|151-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|17|225-preAction
        } else if (displayable == dataFadeForm) {
            if (command == exitCommand4) {//GEN-END:|7-commandAction|17|225-preAction
                // write pre-action user code here
                exitMIDlet();//GEN-LINE:|7-commandAction|18|225-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|19|99-preAction
        } else if (displayable == editAlbumForm) {
            if (command == backToAlbumsCommand) {//GEN-END:|7-commandAction|19|99-preAction
                // write pre-action user code here
                switchDisplayable(null, getAlbumsForm());//GEN-LINE:|7-commandAction|20|99-postAction
            // write post-action user code here
            } else if (command == okCommand) {//GEN-LINE:|7-commandAction|21|65-preAction
                // write pre-action user code here
                System.err.println("Saving: " + getNameField().getString());
                saveAlbum();
                switchDisplayable(null, getAlbumsForm());//GEN-LINE:|7-commandAction|22|65-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|23|148-preAction
        } else if (displayable == firstLoginForm) {
            if (command == okCommand3) {//GEN-END:|7-commandAction|23|148-preAction
                // write pre-action user code here
                areCredentialsSet();//GEN-LINE:|7-commandAction|24|148-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|25|205-preAction
        } else if (displayable == invalidPinForm) {
            if (command == okCommand7) {//GEN-END:|7-commandAction|25|205-preAction
                // write pre-action user code here
                isLockedOut();//GEN-LINE:|7-commandAction|26|205-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|27|211-preAction
        } else if (displayable == lockOutAlert) {
            if (command == exitCommand3) {//GEN-END:|7-commandAction|27|211-preAction
                // write pre-action user code here
                exitMIDlet();//GEN-LINE:|7-commandAction|28|211-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|29|96-preAction
        } else if (displayable == mainForm) {
            if (command == albumsCommand) {//GEN-END:|7-commandAction|29|96-preAction
                // write pre-action user code here
                switchDisplayable(null, getAlbumsForm());//GEN-LINE:|7-commandAction|30|96-postAction
            // write post-action user code here
            } else if (command == exitCommand) {//GEN-LINE:|7-commandAction|31|19-preAction
                // write pre-action user code here
                exitMIDlet();//GEN-LINE:|7-commandAction|32|19-postAction
            // write post-action user code here
            } else if (command == reportCommand) {//GEN-LINE:|7-commandAction|33|241-preAction
                // write pre-action user code here
                switchDisplayable(null, getReportForm());//GEN-LINE:|7-commandAction|34|241-postAction
            // write post-action user code here
            } else if (command == syncCommand) {//GEN-LINE:|7-commandAction|35|26-preAction
                // write pre-action user code here
                hasTimedOut();//GEN-LINE:|7-commandAction|36|26-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|37|261-preAction
        } else if (displayable == reportForm) {
            if (command == okCommand5) {//GEN-END:|7-commandAction|37|261-preAction
                // write pre-action user code here
                switchDisplayable(null, getMainForm());//GEN-LINE:|7-commandAction|38|261-postAction
            // write post-action user code here
                reportForm = null;
                imageItem = null;
            }//GEN-BEGIN:|7-commandAction|39|126-preAction
        } else if (displayable == resultsForm) {
            if (command == okCommand1) {//GEN-END:|7-commandAction|39|126-preAction
                // write pre-action user code here
                switchDisplayable(null, getAlbumsForm());//GEN-LINE:|7-commandAction|40|126-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|41|238-preAction
        } else if (displayable == setCredentialsAlert) {
            if (command == okCommand2) {//GEN-END:|7-commandAction|41|238-preAction
                // write pre-action user code here
                switchDisplayable(null, getFirstLoginForm());//GEN-LINE:|7-commandAction|42|238-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|43|79-preAction
        } else if (displayable == splashScreen) {
            if (command == SplashScreen.DISMISS_COMMAND) {//GEN-END:|7-commandAction|43|79-preAction
                // write pre-action user code here
                isPinSet();//GEN-LINE:|7-commandAction|44|79-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|45|156-preAction
        } else if (displayable == validatingPinScreen) {
            if (command == WaitScreen.FAILURE_COMMAND) {//GEN-END:|7-commandAction|45|156-preAction
                // write pre-action user code here
                switchDisplayable(null, getInvalidPinForm());//GEN-LINE:|7-commandAction|46|156-postAction
            // write post-action user code here
            } else if (command == WaitScreen.SUCCESS_COMMAND) {//GEN-LINE:|7-commandAction|47|155-preAction
                // write pre-action user code here
                switchDisplayable(null, getMainForm());//GEN-LINE:|7-commandAction|48|155-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|49|88-preAction
        } else if (displayable == waitScreen) {
            if (command == WaitScreen.FAILURE_COMMAND) {//GEN-END:|7-commandAction|49|88-preAction
                // write pre-action user code here
                if (syncError != null) {
                    Alert a = getFailureAlert();
                    a.setString("Sync failed: " + syncError);
                }
                switchDisplayable(getFailureAlert(), getMainForm());//GEN-LINE:|7-commandAction|50|88-postAction
            // write post-action user code here
            } else if (command == WaitScreen.SUCCESS_COMMAND) {//GEN-LINE:|7-commandAction|51|87-preAction
                // write pre-action user code here
                SyncResults results = syncMgr.getSyncResults();
                Form f = getResultsForm();
                f.deleteAll();
                f.append(new StringItem("ElapsedTime: ", getElapsedTime()));
                f.append(new StringItem(null, null));
                f.append(new StringItem("CLIENT -> SERVER:", null));
                f.append(new StringItem("Added 	 :", String.valueOf(results.getClientAdditions())));
                f.append(new StringItem("Updated :", String.valueOf(results.getClientUpdates())));
                f.append(new StringItem("Deleted :", String.valueOf(results.getClientDeletions())));
                f.append(new StringItem("SERVER -> CLIENT", null));
                f.append(new StringItem("Added 	 :", String.valueOf(results.getServerAdditions())));
                f.append(new StringItem("Updated :", String.valueOf(results.getServerUpdates())));
                f.append(new StringItem("Deleted :", String.valueOf(results.getServerDeletions())));
                logResults(results);
                switchDisplayable(getSuccessAlert(), getResultsForm());//GEN-LINE:|7-commandAction|52|87-postAction
            // write post-action user code here
            }//GEN-BEGIN:|7-commandAction|53|7-postCommandAction
        }//GEN-END:|7-commandAction|53|7-postCommandAction
    // write post-action user code here
    }//GEN-BEGIN:|7-commandAction|54|
    //</editor-fold>//GEN-END:|7-commandAction|54|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: exitCommand ">//GEN-BEGIN:|18-getter|0|18-preInit
    /**
     * Returns an initiliazed instance of exitCommand component.
     * @return the initialized component instance
     */
    public Command getExitCommand() {
        if (exitCommand == null) {//GEN-END:|18-getter|0|18-preInit
            // write pre-init user code here
            exitCommand = new Command("Exit", Command.EXIT, 0);//GEN-LINE:|18-getter|1|18-postInit
        // write post-init user code here
        }//GEN-BEGIN:|18-getter|2|
        return exitCommand;
    }
    //</editor-fold>//GEN-END:|18-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: mainForm ">//GEN-BEGIN:|14-getter|0|14-preInit
    /**
     * Returns an initiliazed instance of mainForm component.
     * @return the initialized component instance
     */
    public Form getMainForm() {
        if (mainForm == null) {//GEN-END:|14-getter|0|14-preInit
            // write pre-init user code here
            mainForm = new Form(getTitle(), new Item[] { getSyncServer(), getUserName(), getPassword(), getSyncType() });//GEN-BEGIN:|14-getter|1|14-postInit
            mainForm.setTicker(getMainFormTicker());
            mainForm.addCommand(getExitCommand());
            mainForm.addCommand(getSyncCommand());
            mainForm.addCommand(getAlbumsCommand());
            mainForm.addCommand(getReportCommand());
            mainForm.setCommandListener(this);//GEN-END:|14-getter|1|14-postInit
        // write post-init user code here
        }//GEN-BEGIN:|14-getter|2|
        return mainForm;
    }
    //</editor-fold>//GEN-END:|14-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: syncServer ">//GEN-BEGIN:|22-getter|0|22-preInit
    /**
     * Returns an initiliazed instance of syncServer component.
     * @return the initialized component instance
     */
    public TextField getSyncServer() {
        if (syncServer == null) {//GEN-END:|22-getter|0|22-preInit
            // write pre-init user code here
            syncServer = new TextField("sync server url", "", 50, TextField.URL);//GEN-LINE:|22-getter|1|22-postInit
        // write post-init user code here
        }//GEN-BEGIN:|22-getter|2|
        return syncServer;
    }
    //</editor-fold>//GEN-END:|22-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: userName ">//GEN-BEGIN:|23-getter|0|23-preInit
    /**
     * Returns an initiliazed instance of userName component.
     * @return the initialized component instance
     */
    public TextField getUserName() {
        if (userName == null) {//GEN-END:|23-getter|0|23-preInit
            // write pre-init user code here
            userName = new TextField("email", "", 50, TextField.ANY);//GEN-LINE:|23-getter|1|23-postInit
        // write post-init user code here
        }//GEN-BEGIN:|23-getter|2|
        return userName;
    }
    //</editor-fold>//GEN-END:|23-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: password ">//GEN-BEGIN:|24-getter|0|24-preInit
    /**
     * Returns an initiliazed instance of password component.
     * @return the initialized component instance
     */
    public TextField getPassword() {
        if (password == null) {//GEN-END:|24-getter|0|24-preInit
            // write pre-init user code here
            password = new TextField("password", "", 50, TextField.ANY | TextField.PASSWORD | TextField.NON_PREDICTIVE);//GEN-LINE:|24-getter|1|24-postInit
        // write post-init user code here
        }//GEN-BEGIN:|24-getter|2|
        return password;
    }
    //</editor-fold>//GEN-END:|24-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: syncCommand ">//GEN-BEGIN:|25-getter|0|25-preInit
    /**
     * Returns an initiliazed instance of syncCommand component.
     * @return the initialized component instance
     */
    public Command getSyncCommand() {
        if (syncCommand == null) {//GEN-END:|25-getter|0|25-preInit
            // write pre-init user code here
            syncCommand = new Command("Sync", Command.SCREEN, 0);//GEN-LINE:|25-getter|1|25-postInit
        // write post-init user code here
        }//GEN-BEGIN:|25-getter|2|
        return syncCommand;
    }
    //</editor-fold>//GEN-END:|25-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: backToMainCommand ">//GEN-BEGIN:|40-getter|0|40-preInit
    /**
     * Returns an initiliazed instance of backToMainCommand component.
     * @return the initialized component instance
     */
    public Command getBackToMainCommand() {
        if (backToMainCommand == null) {//GEN-END:|40-getter|0|40-preInit
            // write pre-init user code here
            backToMainCommand = new Command("Back", Command.BACK, 0);//GEN-LINE:|40-getter|1|40-postInit
        // write post-init user code here
        }//GEN-BEGIN:|40-getter|2|
        return backToMainCommand;
    }
    //</editor-fold>//GEN-END:|40-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: albumsForm ">//GEN-BEGIN:|33-getter|0|33-preInit
    /**
     * Returns an initiliazed instance of albumsForm component.
     * @return the initialized component instance
     */
    public List getAlbumsForm() {
        if (albumsForm == null) {//GEN-END:|33-getter|0|33-preInit
            // write pre-init user code here
            albumsForm = new List("Albums", Choice.IMPLICIT);//GEN-BEGIN:|33-getter|1|33-postInit
            albumsForm.addCommand(getBackToMainCommand());
            albumsForm.addCommand(getNewAlbumCommand());
            albumsForm.addCommand(getDeleteAlbumCommand());
            albumsForm.addCommand(getEditAlbumCommand());
            albumsForm.setCommandListener(this);//GEN-END:|33-getter|1|33-postInit
        // write post-init user code here
        }//GEN-BEGIN:|33-getter|2|
        return albumsForm;
    }
    //</editor-fold>//GEN-END:|33-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Method: albumsFormAction ">//GEN-BEGIN:|33-action|0|33-preAction
    /**
     * Performs an action assigned to the selected list element in the albumsForm component.
     */
    public void albumsFormAction() {//GEN-END:|33-action|0|33-preAction
        // enter pre-action user code here
        String __selectedString = getAlbumsForm().getString(getAlbumsForm().getSelectedIndex());//GEN-LINE:|33-action|1|33-postAction
        // enter post-action user code here
        System.err.println(__selectedString);
    }//GEN-BEGIN:|33-action|2|
    //</editor-fold>//GEN-END:|33-action|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: syncType ">//GEN-BEGIN:|43-getter|0|43-preInit
    /**
     * Returns an initiliazed instance of syncType component.
     * @return the initialized component instance
     */
    public ChoiceGroup getSyncType() {
        if (syncType == null) {//GEN-END:|43-getter|0|43-preInit
            // write pre-init user code here
            syncType = new ChoiceGroup("syncType", Choice.EXCLUSIVE);//GEN-BEGIN:|43-getter|1|43-postInit
            syncType.append("Two-way sync", null);
            syncType.append("Slow sync", null);
            syncType.append("One-way sync from client", null);
            syncType.append("Refresh sync from client", null);
            syncType.append("One-way sync from server", null);
            syncType.append("Refresh sync from server", null);
            syncType.setSelectedFlags(new boolean[] { true, false, false, false, false, false });//GEN-END:|43-getter|1|43-postInit
        // write post-init user code here
        }//GEN-BEGIN:|43-getter|2|
        return syncType;
    }
    //</editor-fold>//GEN-END:|43-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: mainFormTicker ">//GEN-BEGIN:|57-getter|0|57-preInit
    /**
     * Returns an initiliazed instance of mainFormTicker component.
     * @return the initialized component instance
     */
    public Ticker getMainFormTicker() {
        if (mainFormTicker == null) {//GEN-END:|57-getter|0|57-preInit
            // write pre-init user code here
            mainFormTicker = new Ticker("Press \'sync\' to get a list of albums!");//GEN-LINE:|57-getter|1|57-postInit
        // write post-init user code here
        }//GEN-BEGIN:|57-getter|2|
        return mainFormTicker;
    }
    //</editor-fold>//GEN-END:|57-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: newAlbumCommand ">//GEN-BEGIN:|59-getter|0|59-preInit
    /**
     * Returns an initiliazed instance of newAlbumCommand component.
     * @return the initialized component instance
     */
    public Command getNewAlbumCommand() {
        if (newAlbumCommand == null) {//GEN-END:|59-getter|0|59-preInit
            // write pre-init user code here
            newAlbumCommand = new Command("New Album", Command.SCREEN, 0);//GEN-LINE:|59-getter|1|59-postInit
        // write post-init user code here
        }//GEN-BEGIN:|59-getter|2|
        return newAlbumCommand;
    }
    //</editor-fold>//GEN-END:|59-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand ">//GEN-BEGIN:|64-getter|0|64-preInit
    /**
     * Returns an initiliazed instance of okCommand component.
     * @return the initialized component instance
     */
    public Command getOkCommand() {
        if (okCommand == null) {//GEN-END:|64-getter|0|64-preInit
            // write pre-init user code here
            okCommand = new Command("Ok", Command.OK, 0);//GEN-LINE:|64-getter|1|64-postInit
        // write post-init user code here
        }//GEN-BEGIN:|64-getter|2|
        return okCommand;
    }
    //</editor-fold>//GEN-END:|64-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: editAlbumTicker ">//GEN-BEGIN:|66-getter|0|66-preInit
    /**
     * Returns an initiliazed instance of editAlbumTicker component.
     * @return the initialized component instance
     */
    public Ticker getEditAlbumTicker() {
        if (editAlbumTicker == null) {//GEN-END:|66-getter|0|66-preInit
            // write pre-init user code here
            editAlbumTicker = new Ticker("Enter album details and hit \'OK\' or hit \'back\' to return");//GEN-LINE:|66-getter|1|66-postInit
        // write post-init user code here
        }//GEN-BEGIN:|66-getter|2|
        return editAlbumTicker;
    }
    //</editor-fold>//GEN-END:|66-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: editAlbumForm ">//GEN-BEGIN:|61-getter|0|61-preInit
    /**
     * Returns an initiliazed instance of editAlbumForm component.
     * @return the initialized component instance
     */
    public Form getEditAlbumForm() {
        if (editAlbumForm == null) {//GEN-END:|61-getter|0|61-preInit
            // write pre-init user code here
            editAlbumForm = new Form("Edit Album Details", new Item[] { getNameField(), getArtistField(), getDateField(), getRatingField() });//GEN-BEGIN:|61-getter|1|61-postInit
            editAlbumForm.setTicker(getEditAlbumTicker());
            editAlbumForm.addCommand(getOkCommand());
            editAlbumForm.addCommand(getBackToAlbumsCommand());
            editAlbumForm.setCommandListener(this);//GEN-END:|61-getter|1|61-postInit
        // write post-init user code here
        }//GEN-BEGIN:|61-getter|2|
        return editAlbumForm;
    }
    //</editor-fold>//GEN-END:|61-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: dukeImage ">//GEN-BEGIN:|81-getter|0|81-preInit
    /**
     * Returns an initiliazed instance of dukeImage component.
     * @return the initialized component instance
     */
    public Image getDukeImage() {
        if (dukeImage == null) {//GEN-END:|81-getter|0|81-preInit
            // write pre-init user code here
            try {//GEN-BEGIN:|81-getter|1|81-@java.io.IOException
                dukeImage = Image.createImage("/toolkit_duke.jpg");
            } catch (java.io.IOException e) {//GEN-END:|81-getter|1|81-@java.io.IOException
                e.printStackTrace();
            }//GEN-LINE:|81-getter|2|81-postInit
        // write post-init user code here
        }//GEN-BEGIN:|81-getter|3|
        return dukeImage;
    }
    //</editor-fold>//GEN-END:|81-getter|3|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: splashScreen ">//GEN-BEGIN:|77-getter|0|77-preInit
    /**
     * Returns an initiliazed instance of splashScreen component.
     * @return the initialized component instance
     */
    public SplashScreen getSplashScreen() {
        if (splashScreen == null) {//GEN-END:|77-getter|0|77-preInit
        // write pre-init user code here
            splashScreen = new SplashScreen(getDisplay());//GEN-BEGIN:|77-getter|1|77-postInit
            splashScreen.setTitle("SGMP JDBC Client Sample");
            splashScreen.setCommandListener(this);
            splashScreen.setFullScreenMode(true);
            splashScreen.setImage(getDukeImage());
            splashScreen.setText("");
            splashScreen.setTimeout(1000);//GEN-END:|77-getter|1|77-postInit
    // write post-init user code here
        }//GEN-BEGIN:|77-getter|2|
        return splashScreen;
    }
    //</editor-fold>//GEN-END:|77-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: waitScreen ">//GEN-BEGIN:|84-getter|0|84-preInit
    /**
     * Returns an initiliazed instance of waitScreen component.
     * @return the initialized component instance
     */
    public WaitScreen getWaitScreen() {
        if (waitScreen == null) {//GEN-END:|84-getter|0|84-preInit
        // write pre-init user code here
            waitScreen = new WaitScreen(getDisplay());//GEN-BEGIN:|84-getter|1|84-postInit
            waitScreen.setTitle("waitScreen");
            waitScreen.setCommandListener(this);
            waitScreen.setImage(getWaitImage());
            waitScreen.setText("Synchronization in progress...");
            waitScreen.setTask(getSynchronizeTask());//GEN-END:|84-getter|1|84-postInit
    // write post-init user code here
        }//GEN-BEGIN:|84-getter|2|
        return waitScreen;
    }
    //</editor-fold>//GEN-END:|84-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: failureAlert ">//GEN-BEGIN:|91-getter|0|91-preInit
    /**
     * Returns an initiliazed instance of failureAlert component.
     * @return the initialized component instance
     */
    public Alert getFailureAlert() {
        if (failureAlert == null) {//GEN-END:|91-getter|0|91-preInit
        // write pre-init user code here
            failureAlert = new Alert("Failure", "Sync Failed!", null, AlertType.ERROR);//GEN-BEGIN:|91-getter|1|91-postInit
            failureAlert.setTimeout(Alert.FOREVER);//GEN-END:|91-getter|1|91-postInit
    // write post-init user code here
        }//GEN-BEGIN:|91-getter|2|
        return failureAlert;
    }
    //</editor-fold>//GEN-END:|91-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: successAlert ">//GEN-BEGIN:|93-getter|0|93-preInit
    /**
     * Returns an initiliazed instance of successAlert component.
     * @return the initialized component instance
     */
    public Alert getSuccessAlert() {
        if (successAlert == null) {//GEN-END:|93-getter|0|93-preInit
        // write pre-init user code here
            successAlert = new Alert("Success!", "Sync Successful!", null, AlertType.INFO);//GEN-BEGIN:|93-getter|1|93-postInit
            successAlert.setIndicator(getIndicator());
            successAlert.setTimeout(2000);//GEN-END:|93-getter|1|93-postInit
    // write post-init user code here
        }//GEN-BEGIN:|93-getter|2|
        return successAlert;
    }
    //</editor-fold>//GEN-END:|93-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: albumsCommand ">//GEN-BEGIN:|95-getter|0|95-preInit
    /**
     * Returns an initiliazed instance of albumsCommand component.
     * @return the initialized component instance
     */
    public Command getAlbumsCommand() {
        if (albumsCommand == null) {//GEN-END:|95-getter|0|95-preInit
        // write pre-init user code here
            albumsCommand = new Command("Albums", Command.SCREEN, 0);//GEN-LINE:|95-getter|1|95-postInit
    // write post-init user code here
        }//GEN-BEGIN:|95-getter|2|
        return albumsCommand;
    }
    //</editor-fold>//GEN-END:|95-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: backToAlbumsCommand ">//GEN-BEGIN:|98-getter|0|98-preInit
    /**
     * Returns an initiliazed instance of backToAlbumsCommand component.
     * @return the initialized component instance
     */
    public Command getBackToAlbumsCommand() {
        if (backToAlbumsCommand == null) {//GEN-END:|98-getter|0|98-preInit
        // write pre-init user code here
            backToAlbumsCommand = new Command("Back", Command.BACK, 0);//GEN-LINE:|98-getter|1|98-postInit
    // write post-init user code here
        }//GEN-BEGIN:|98-getter|2|
        return backToAlbumsCommand;
    }
    //</editor-fold>//GEN-END:|98-getter|2|

    //<editor-fold defaultstate="collapsed" desc=" Generated Getter: indicator ">//GEN-BEGIN:|102-getter|0|102-preInit
    /**
     * Returns an initiliazed instance of indicator component.
     * @return the initialized component instance
     */
    public Gauge getIndicator() {
        if (indicator == null) {//GEN-END:|102-getter|0|102-preInit
        // write pre-init user code here
            indicator = new Gauge(null, false, 100, 50);//GEN-LINE:|102-getter|1|102-postInit
        // write post-init user code here
        indicator.setValue(Gauge.CONTINUOUS_RUNNING);
        }//GEN-BEGIN:|102-getter|2|
        return indicator;
    }
    //</editor-fold>//GEN-END:|102-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: nameField ">//GEN-BEGIN:|103-getter|0|103-preInit
/**
 * Returns an initiliazed instance of nameField component.
 * @return the initialized component instance
 */
public TextField getNameField() {
    if (nameField == null) {//GEN-END:|103-getter|0|103-preInit
        // write pre-init user code here
        nameField = new TextField("Name", null, 32, TextField.ANY);//GEN-LINE:|103-getter|1|103-postInit
    // write post-init user code here
    }//GEN-BEGIN:|103-getter|2|
    return nameField;
}
//</editor-fold>//GEN-END:|103-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: artistField ">//GEN-BEGIN:|104-getter|0|104-preInit
/**
 * Returns an initiliazed instance of artistField component.
 * @return the initialized component instance
 */
public TextField getArtistField() {
    if (artistField == null) {//GEN-END:|104-getter|0|104-preInit
        // write pre-init user code here
        artistField = new TextField("Artist", null, 32, TextField.ANY);//GEN-LINE:|104-getter|1|104-postInit
    // write post-init user code here
    }//GEN-BEGIN:|104-getter|2|
    return artistField;
}
//</editor-fold>//GEN-END:|104-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: dateField ">//GEN-BEGIN:|105-getter|0|105-preInit
/**
 * Returns an initiliazed instance of dateField component.
 * @return the initialized component instance
 */
public TextField getDateField() {
    if (dateField == null) {//GEN-END:|105-getter|0|105-preInit
        // write pre-init user code here
        dateField = new TextField("Publish Date (YYYYMMDD)", null, 32, TextField.ANY);//GEN-LINE:|105-getter|1|105-postInit
    // write post-init user code here
    }//GEN-BEGIN:|105-getter|2|
    return dateField;
}
//</editor-fold>//GEN-END:|105-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: ratingField ">//GEN-BEGIN:|106-getter|0|106-preInit
/**
 * Returns an initiliazed instance of ratingField component.
 * @return the initialized component instance
 */
public TextField getRatingField() {
    if (ratingField == null) {//GEN-END:|106-getter|0|106-preInit
        // write pre-init user code here
        ratingField = new TextField("Rating", null, 32, TextField.NUMERIC);//GEN-LINE:|106-getter|1|106-postInit
    // write post-init user code here
    }//GEN-BEGIN:|106-getter|2|
    return ratingField;
}
//</editor-fold>//GEN-END:|106-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: albumDetailsForm ">//GEN-BEGIN:|107-getter|0|107-preInit
/**
 * Returns an initiliazed instance of albumDetailsForm component.
 * @return the initialized component instance
 */
public Form getAlbumDetailsForm() {
    if (albumDetailsForm == null) {//GEN-END:|107-getter|0|107-preInit
        // write pre-init user code here
        albumDetailsForm = new Form("Album Details");//GEN-BEGIN:|107-getter|1|107-postInit
        albumDetailsForm.addCommand(getBackToAlbumsCommand());
        albumDetailsForm.setCommandListener(this);//GEN-END:|107-getter|1|107-postInit
    // write post-init user code here
    }//GEN-BEGIN:|107-getter|2|
    return albumDetailsForm;
}
//</editor-fold>//GEN-END:|107-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: deleteAlbumCommand ">//GEN-BEGIN:|119-getter|0|119-preInit
/**
 * Returns an initiliazed instance of deleteAlbumCommand component.
 * @return the initialized component instance
 */
public Command getDeleteAlbumCommand() {
    if (deleteAlbumCommand == null) {//GEN-END:|119-getter|0|119-preInit
        // write pre-init user code here
        deleteAlbumCommand = new Command("Delete Album", Command.SCREEN, 0);//GEN-LINE:|119-getter|1|119-postInit
    // write post-init user code here
    }//GEN-BEGIN:|119-getter|2|
    return deleteAlbumCommand;
}
//</editor-fold>//GEN-END:|119-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: synchronizeTask ">//GEN-BEGIN:|122-getter|0|122-preInit
/**
 * Returns an initiliazed instance of synchronizeTask component.
 * @return the initialized component instance
 */
public SimpleCancellableTask getSynchronizeTask() {
    if (synchronizeTask == null) {//GEN-END:|122-getter|0|122-preInit
        // write pre-init user code here
        synchronizeTask = new SimpleCancellableTask();//GEN-BEGIN:|122-getter|1|122-execute
        synchronizeTask.setExecutable(new org.netbeans.microedition.util.Executable() {
            public void execute() throws Exception {//GEN-END:|122-getter|1|122-execute
                // write task-execution user code here
                System.err.println("Beginning synchronization: " + getSelectedSyncType().getValue());
                startTime = System.currentTimeMillis();
                try {
                    syncMgr.setCredentials(
                            getUserName().getString(),
                            getPassword().getString(),
                            getSyncServer().getString());
                    syncMgr.sync(getSelectedSyncType());
                    System.err.println("Synchronization complete.");
                } catch (Exception e) {
                    syncError = e.getMessage();
                    System.err.println("midlet.getSynchronizeTask");
                    throw e;
                }
            }//GEN-BEGIN:|122-getter|2|122-postInit
        });//GEN-END:|122-getter|2|122-postInit
    // write post-init user code here
    }//GEN-BEGIN:|122-getter|3|
    return synchronizeTask;
}
//</editor-fold>//GEN-END:|122-getter|3|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: waitImage ">//GEN-BEGIN:|123-getter|0|123-preInit
/**
 * Returns an initiliazed instance of waitImage component.
 * @return the initialized component instance
 */
public Image getWaitImage() {
    if (waitImage == null) {//GEN-END:|123-getter|0|123-preInit
        // write pre-init user code here
        try {//GEN-BEGIN:|123-getter|1|123-@java.io.IOException
            waitImage = Image.createImage("/wait.jpg");
        } catch (java.io.IOException e) {//GEN-END:|123-getter|1|123-@java.io.IOException
            e.printStackTrace();
        }//GEN-LINE:|123-getter|2|123-postInit
    // write post-init user code here
    }//GEN-BEGIN:|123-getter|3|
    return waitImage;
}
//</editor-fold>//GEN-END:|123-getter|3|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand1 ">//GEN-BEGIN:|125-getter|0|125-preInit
/**
 * Returns an initiliazed instance of okCommand1 component.
 * @return the initialized component instance
 */
public Command getOkCommand1() {
    if (okCommand1 == null) {//GEN-END:|125-getter|0|125-preInit
        // write pre-init user code here
        okCommand1 = new Command("Ok", Command.OK, 0);//GEN-LINE:|125-getter|1|125-postInit
    // write post-init user code here
    }//GEN-BEGIN:|125-getter|2|
    return okCommand1;
}
//</editor-fold>//GEN-END:|125-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: resultsForm ">//GEN-BEGIN:|124-getter|0|124-preInit
/**
 * Returns an initiliazed instance of resultsForm component.
 * @return the initialized component instance
 */
public Form getResultsForm() {
    if (resultsForm == null) {//GEN-END:|124-getter|0|124-preInit
        // write pre-init user code here
        resultsForm = new Form("Synchronization Results");//GEN-BEGIN:|124-getter|1|124-postInit
        resultsForm.addCommand(getOkCommand1());
        resultsForm.setCommandListener(this);//GEN-END:|124-getter|1|124-postInit
    // write post-init user code here
    }//GEN-BEGIN:|124-getter|2|
    return resultsForm;
}
//</editor-fold>//GEN-END:|124-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: editAlbumCommand ">//GEN-BEGIN:|128-getter|0|128-preInit
/**
 * Returns an initiliazed instance of editAlbumCommand component.
 * @return the initialized component instance
 */
public Command getEditAlbumCommand() {
    if (editAlbumCommand == null) {//GEN-END:|128-getter|0|128-preInit
        // write pre-init user code here
        editAlbumCommand = new Command("Edit Album", Command.SCREEN, 0);//GEN-LINE:|128-getter|1|128-postInit
    // write post-init user code here
    }//GEN-BEGIN:|128-getter|2|
    return editAlbumCommand;
}
//</editor-fold>//GEN-END:|128-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Method: isPinSet ">//GEN-BEGIN:|137-if|0|137-preIf
/**
 * Performs an action assigned to the isPinSet if-point.
 */
public void isPinSet() {//GEN-END:|137-if|0|137-preIf
    // enter pre-if user code here
    if (securityMgr.isPinSet()) {//GEN-LINE:|137-if|1|138-preAction
        // write pre-action user code here
        isLockedOut();//GEN-LINE:|137-if|2|138-postAction
    // write post-action user code here
    } else {//GEN-LINE:|137-if|3|139-preAction
        // write pre-action user code here
        switchDisplayable(null, getFirstLoginForm());//GEN-LINE:|137-if|4|139-postAction
    // write post-action user code here
    }//GEN-LINE:|137-if|5|137-postIf
// enter post-if user code here
}//GEN-BEGIN:|137-if|6|
//</editor-fold>//GEN-END:|137-if|6|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand3 ">//GEN-BEGIN:|147-getter|0|147-preInit
/**
 * Returns an initiliazed instance of okCommand3 component.
 * @return the initialized component instance
 */
public Command getOkCommand3() {
    if (okCommand3 == null) {//GEN-END:|147-getter|0|147-preInit
        // write pre-init user code here
        okCommand3 = new Command("Ok", Command.OK, 0);//GEN-LINE:|147-getter|1|147-postInit
    // write post-init user code here
    }//GEN-BEGIN:|147-getter|2|
    return okCommand3;
}
//</editor-fold>//GEN-END:|147-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand4 ">//GEN-BEGIN:|150-getter|0|150-preInit
/**
 * Returns an initiliazed instance of okCommand4 component.
 * @return the initialized component instance
 */
public Command getOkCommand4() {
    if (okCommand4 == null) {//GEN-END:|150-getter|0|150-preInit
        // write pre-init user code here
        okCommand4 = new Command("Ok", Command.OK, 0);//GEN-LINE:|150-getter|1|150-postInit
    // write post-init user code here
    }//GEN-BEGIN:|150-getter|2|
    return okCommand4;
}
//</editor-fold>//GEN-END:|150-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: firstLoginForm ">//GEN-BEGIN:|136-getter|0|136-preInit
/**
 * Returns an initiliazed instance of firstLoginForm component.
 * @return the initialized component instance
 */
public Form getFirstLoginForm() {
    if (firstLoginForm == null) {//GEN-END:|136-getter|0|136-preInit
        // write pre-init user code here
        firstLoginForm = new Form("Initialize PIN", new Item[] { getSecretField(), getInitialPinField(), getSpacer(), getInstructionsItem() });//GEN-BEGIN:|136-getter|1|136-postInit
        firstLoginForm.addCommand(getOkCommand3());
        firstLoginForm.setCommandListener(this);//GEN-END:|136-getter|1|136-postInit
    // write post-init user code here
    }//GEN-BEGIN:|136-getter|2|
    return firstLoginForm;
}
//</editor-fold>//GEN-END:|136-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: authForm ">//GEN-BEGIN:|141-getter|0|141-preInit
/**
 * Returns an initiliazed instance of authForm component.
 * @return the initialized component instance
 */
public Form getAuthForm() {
    if (authForm == null) {//GEN-END:|141-getter|0|141-preInit
        // write pre-init user code here
        authForm = new Form("Enter PIN", new Item[] { getPinField(), getSpacer1(), getStringItem() });//GEN-BEGIN:|141-getter|1|141-postInit
        authForm.addCommand(getOkCommand4());
        authForm.addCommand(getExitCommand2());
        authForm.setCommandListener(this);//GEN-END:|141-getter|1|141-postInit
    // write post-init user code here
    }//GEN-BEGIN:|141-getter|2|
    return authForm;
}
//</editor-fold>//GEN-END:|141-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: validatingPinScreen ">//GEN-BEGIN:|154-getter|0|154-preInit
/**
 * Returns an initiliazed instance of validatingPinScreen component.
 * @return the initialized component instance
 */
public WaitScreen getValidatingPinScreen() {
    if (validatingPinScreen == null) {//GEN-END:|154-getter|0|154-preInit
        // write pre-init user code here
        validatingPinScreen = new WaitScreen(getDisplay());//GEN-BEGIN:|154-getter|1|154-postInit
        validatingPinScreen.setTitle("Validating PIN");
        validatingPinScreen.setCommandListener(this);
        validatingPinScreen.setImage(getWaitImage());
        validatingPinScreen.setText("validating pin...");
        validatingPinScreen.setTask(getValidatePinTask());//GEN-END:|154-getter|1|154-postInit
    // write post-init user code here
    }//GEN-BEGIN:|154-getter|2|
    return validatingPinScreen;
}
//</editor-fold>//GEN-END:|154-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: validatePinTask ">//GEN-BEGIN:|169-getter|0|169-preInit
/**
 * Returns an initiliazed instance of validatePinTask component.
 * @return the initialized component instance
 */
public SimpleCancellableTask getValidatePinTask() {
    if (validatePinTask == null) {//GEN-END:|169-getter|0|169-preInit
        // write pre-init user code here
        validatePinTask = new SimpleCancellableTask();//GEN-BEGIN:|169-getter|1|169-execute
        validatePinTask.setExecutable(new org.netbeans.microedition.util.Executable() {
            public void execute() throws Exception {//GEN-END:|169-getter|1|169-execute
                // write task-execution user code here
                final String pin = getPinField().getString();
                System.err.println("Validating pin: " + pin);
                boolean valid = securityMgr.validatePin(pin);
                Thread.sleep(1500);
                if (!valid) {
                    throw new Exception("invalid pin");
                }
                securityMgr.setKey(securityMgr.computeKey(pin));
            }//GEN-BEGIN:|169-getter|2|169-postInit
        });//GEN-END:|169-getter|2|169-postInit
    // write post-init user code here
    }//GEN-BEGIN:|169-getter|3|
    return validatePinTask;
}
//</editor-fold>//GEN-END:|169-getter|3|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: secretField ">//GEN-BEGIN:|162-getter|0|162-preInit
/**
 * Returns an initiliazed instance of secretField component.
 * @return the initialized component instance
 */
public TextField getSecretField() {
    if (secretField == null) {//GEN-END:|162-getter|0|162-preInit
        // write pre-init user code here
        secretField = new TextField("Enter Secret -> ", null, 32, TextField.ANY);//GEN-LINE:|162-getter|1|162-postInit
    // write post-init user code here
    }//GEN-BEGIN:|162-getter|2|
    return secretField;
}
//</editor-fold>//GEN-END:|162-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: initialPinField ">//GEN-BEGIN:|163-getter|0|163-preInit
/**
 * Returns an initiliazed instance of initialPinField component.
 * @return the initialized component instance
 */
public TextField getInitialPinField() {
    if (initialPinField == null) {//GEN-END:|163-getter|0|163-preInit
        // write pre-init user code here
        initialPinField = new TextField("Set Your PIN -> ", null, 32, TextField.ANY);//GEN-LINE:|163-getter|1|163-postInit
    // write post-init user code here
    }//GEN-BEGIN:|163-getter|2|
    return initialPinField;
}
//</editor-fold>//GEN-END:|163-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: spacer ">//GEN-BEGIN:|164-getter|0|164-preInit
/**
 * Returns an initiliazed instance of spacer component.
 * @return the initialized component instance
 */
public Spacer getSpacer() {
    if (spacer == null) {//GEN-END:|164-getter|0|164-preInit
        // write pre-init user code here
        spacer = new Spacer(16, 1);//GEN-LINE:|164-getter|1|164-postInit
    // write post-init user code here
    }//GEN-BEGIN:|164-getter|2|
    return spacer;
}
//</editor-fold>//GEN-END:|164-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: instructionsItem ">//GEN-BEGIN:|165-getter|0|165-preInit
/**
 * Returns an initiliazed instance of instructionsItem component.
 * @return the initialized component instance
 */
public StringItem getInstructionsItem() {
    if (instructionsItem == null) {//GEN-END:|165-getter|0|165-preInit
        // write pre-init user code here
        instructionsItem = new StringItem("Instructions", "You need to select a PIN number.  Enter a long random sequence of keypresses as your secret and then carefully select an alphanumeric PIN that you can remember.  You DO NOT need to remember the secret.");//GEN-LINE:|165-getter|1|165-postInit
    // write post-init user code here
    }//GEN-BEGIN:|165-getter|2|
    return instructionsItem;
}
//</editor-fold>//GEN-END:|165-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: pinField ">//GEN-BEGIN:|166-getter|0|166-preInit
/**
 * Returns an initiliazed instance of pinField component.
 * @return the initialized component instance
 */
public TextField getPinField() {
    if (pinField == null) {//GEN-END:|166-getter|0|166-preInit
        // write pre-init user code here
        pinField = new TextField("PIN", null, 32, TextField.ANY);//GEN-LINE:|166-getter|1|166-postInit
    // write post-init user code here
    }//GEN-BEGIN:|166-getter|2|
    return pinField;
}
//</editor-fold>//GEN-END:|166-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: spacer1 ">//GEN-BEGIN:|167-getter|0|167-preInit
/**
 * Returns an initiliazed instance of spacer1 component.
 * @return the initialized component instance
 */
public Spacer getSpacer1() {
    if (spacer1 == null) {//GEN-END:|167-getter|0|167-preInit
        // write pre-init user code here
        spacer1 = new Spacer(16, 1);//GEN-LINE:|167-getter|1|167-postInit
    // write post-init user code here
    }//GEN-BEGIN:|167-getter|2|
    return spacer1;
}
//</editor-fold>//GEN-END:|167-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: stringItem ">//GEN-BEGIN:|168-getter|0|168-preInit
/**
 * Returns an initiliazed instance of stringItem component.
 * @return the initialized component instance
 */
public StringItem getStringItem() {
    if (stringItem == null) {//GEN-END:|168-getter|0|168-preInit
        // write pre-init user code here
        stringItem = new StringItem("Instructions", "Enter your PIN");//GEN-LINE:|168-getter|1|168-postInit
    // write post-init user code here
    }//GEN-BEGIN:|168-getter|2|
    return stringItem;
}
//</editor-fold>//GEN-END:|168-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: exitCommand2 ">//GEN-BEGIN:|190-getter|0|190-preInit
/**
 * Returns an initiliazed instance of exitCommand2 component.
 * @return the initialized component instance
 */
public Command getExitCommand2() {
    if (exitCommand2 == null) {//GEN-END:|190-getter|0|190-preInit
        // write pre-init user code here
        exitCommand2 = new Command("Exit", Command.EXIT, 0);//GEN-LINE:|190-getter|1|190-postInit
    // write post-init user code here
    }//GEN-BEGIN:|190-getter|2|
    return exitCommand2;
}
//</editor-fold>//GEN-END:|190-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Method: isLockedOut ">//GEN-BEGIN:|194-if|0|194-preIf
/**
 * Performs an action assigned to the isLockedOut if-point.
 */
public void isLockedOut() {//GEN-END:|194-if|0|194-preIf
    // enter pre-if user code here
    if (securityMgr.getValidationAttempts() >= securityMgr.getMaxValidationAttempts()) {//GEN-LINE:|194-if|1|195-preAction
        // write pre-action user code here
        securityMgr.destroyBusinessObjects(syncMgr);
        switchDisplayable(null, getLockOutAlert());//GEN-LINE:|194-if|2|195-postAction
    // write post-action user code here
    } else {//GEN-LINE:|194-if|3|196-preAction
        // write pre-action user code here
        Form f = getAuthForm();
        if (f.size() > 2) {
            f.delete(2);
        }
        f.append(
                new StringItem(
                "Remaining login attempts:",
                String.valueOf(securityMgr.getMaxValidationAttempts() - securityMgr.getValidationAttempts())));
        getPinField().setString(null);
        switchDisplayable(null, getAuthForm());//GEN-LINE:|194-if|4|196-postAction
    // write post-action user code here
    }//GEN-LINE:|194-if|5|194-postIf
// enter post-if user code here
}//GEN-BEGIN:|194-if|6|
//</editor-fold>//GEN-END:|194-if|6|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand7 ">//GEN-BEGIN:|204-getter|0|204-preInit
/**
 * Returns an initiliazed instance of okCommand7 component.
 * @return the initialized component instance
 */
public Command getOkCommand7() {
    if (okCommand7 == null) {//GEN-END:|204-getter|0|204-preInit
        // write pre-init user code here
        okCommand7 = new Command("Ok", Command.OK, 0);//GEN-LINE:|204-getter|1|204-postInit
    // write post-init user code here
    }//GEN-BEGIN:|204-getter|2|
    return okCommand7;
}
//</editor-fold>//GEN-END:|204-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: invalidPinForm ">//GEN-BEGIN:|203-getter|0|203-preInit
/**
 * Returns an initiliazed instance of invalidPinForm component.
 * @return the initialized component instance
 */
public Form getInvalidPinForm() {
    if (invalidPinForm == null) {//GEN-END:|203-getter|0|203-preInit
        // write pre-init user code here
        invalidPinForm = new Form("Invalid Pin", new Item[] { getStringItem1() });//GEN-BEGIN:|203-getter|1|203-postInit
        invalidPinForm.addCommand(getOkCommand7());
        invalidPinForm.setCommandListener(this);//GEN-END:|203-getter|1|203-postInit
    // write post-init user code here
    }//GEN-BEGIN:|203-getter|2|
    return invalidPinForm;
}
//</editor-fold>//GEN-END:|203-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: stringItem1 ">//GEN-BEGIN:|207-getter|0|207-preInit
/**
 * Returns an initiliazed instance of stringItem1 component.
 * @return the initialized component instance
 */
public StringItem getStringItem1() {
    if (stringItem1 == null) {//GEN-END:|207-getter|0|207-preInit
        // write pre-init user code here
        stringItem1 = new StringItem("Invalid Pin!", "You have entered and invalid pin", Item.PLAIN);//GEN-LINE:|207-getter|1|207-postInit
    // write post-init user code here
    }//GEN-BEGIN:|207-getter|2|
    return stringItem1;
}
//</editor-fold>//GEN-END:|207-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: exitCommand3 ">//GEN-BEGIN:|210-getter|0|210-preInit
/**
 * Returns an initiliazed instance of exitCommand3 component.
 * @return the initialized component instance
 */
public Command getExitCommand3() {
    if (exitCommand3 == null) {//GEN-END:|210-getter|0|210-preInit
        // write pre-init user code here
        exitCommand3 = new Command("Exit", Command.EXIT, 0);//GEN-LINE:|210-getter|1|210-postInit
    // write post-init user code here
    }//GEN-BEGIN:|210-getter|2|
    return exitCommand3;
}
//</editor-fold>//GEN-END:|210-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: lockOutAlert ">//GEN-BEGIN:|208-getter|0|208-preInit
/**
 * Returns an initiliazed instance of lockOutAlert component.
 * @return the initialized component instance
 */
public Alert getLockOutAlert() {
    if (lockOutAlert == null) {//GEN-END:|208-getter|0|208-preInit
        // write pre-init user code here
        lockOutAlert = new Alert("Lock Out", "You have exceeded the maximum number of login attempts.  All data has been erased and the application is now locked.", null, null);//GEN-BEGIN:|208-getter|1|208-postInit
        lockOutAlert.addCommand(getExitCommand3());
        lockOutAlert.setCommandListener(this);
        lockOutAlert.setTimeout(Alert.FOREVER);//GEN-END:|208-getter|1|208-postInit
    // write post-init user code here
    }//GEN-BEGIN:|208-getter|2|
    return lockOutAlert;
}
//</editor-fold>//GEN-END:|208-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Method: hasTimedOut ">//GEN-BEGIN:|219-if|0|219-preIf
/**
 * Performs an action assigned to the hasTimedOut if-point.
 */
public void hasTimedOut() {//GEN-END:|219-if|0|219-preIf
    // enter pre-if user code here
    if (securityMgr.getRemainingQuietTime(syncMgr)==0) {//GEN-LINE:|219-if|1|220-preAction
        // write pre-action user code here
        System.err.println("Timeout - destroying data...");
        securityMgr.destroyBusinessObjects(syncMgr);
        switchDisplayable(null, getDataFadeForm());//GEN-LINE:|219-if|2|220-postAction
    // write post-action user code here
    } else {//GEN-LINE:|219-if|3|221-preAction
        // write pre-action user code here
        switchDisplayable(null, getWaitScreen());//GEN-LINE:|219-if|4|221-postAction
    // write post-action user code here
    }//GEN-LINE:|219-if|5|219-postIf
// enter post-if user code here
}//GEN-BEGIN:|219-if|6|
//</editor-fold>//GEN-END:|219-if|6|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: exitCommand4 ">//GEN-BEGIN:|224-getter|0|224-preInit
/**
 * Returns an initiliazed instance of exitCommand4 component.
 * @return the initialized component instance
 */
public Command getExitCommand4() {
    if (exitCommand4 == null) {//GEN-END:|224-getter|0|224-preInit
        // write pre-init user code here
        exitCommand4 = new Command("Exit", Command.EXIT, 0);//GEN-LINE:|224-getter|1|224-postInit
    // write post-init user code here
    }//GEN-BEGIN:|224-getter|2|
    return exitCommand4;
}
//</editor-fold>//GEN-END:|224-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: dataFadeForm ">//GEN-BEGIN:|222-getter|0|222-preInit
/**
 * Returns an initiliazed instance of dataFadeForm component.
 * @return the initialized component instance
 */
public Form getDataFadeForm() {
    if (dataFadeForm == null) {//GEN-END:|222-getter|0|222-preInit
        // write pre-init user code here
        dataFadeForm = new Form("Data Fade Lock-Out", new Item[] { getStringItem9() });//GEN-BEGIN:|222-getter|1|222-postInit
        dataFadeForm.addCommand(getExitCommand4());
        dataFadeForm.setCommandListener(this);//GEN-END:|222-getter|1|222-postInit
    // write post-init user code here
    }//GEN-BEGIN:|222-getter|2|
    return dataFadeForm;
}
//</editor-fold>//GEN-END:|222-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: stringItem9 ">//GEN-BEGIN:|229-getter|0|229-preInit
/**
 * Returns an initiliazed instance of stringItem9 component.
 * @return the initialized component instance
 */
public StringItem getStringItem9() {
    if (stringItem9 == null) {//GEN-END:|229-getter|0|229-preInit
        // write pre-init user code here
        stringItem9 = new StringItem("Lock-out", "Too much time has elapsed since the last successful synchronization All of your records have been deleted.  Restart the application and perform a sync.");//GEN-LINE:|229-getter|1|229-postInit
    // write post-init user code here
    }//GEN-BEGIN:|229-getter|2|
    return stringItem9;
}
//</editor-fold>//GEN-END:|229-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Method: areCredentialsSet ">//GEN-BEGIN:|230-if|0|230-preIf
/**
 * Performs an action assigned to the areCredentialsSet if-point.
 */
public void areCredentialsSet() {//GEN-END:|230-if|0|230-preIf
    // enter pre-if user code here
    if (getInitialPinField().getString().trim().length()!=0 && getSecretField().getString().trim().length()!=0) {//GEN-LINE:|230-if|1|231-preAction
        // write pre-action user code here
        byte[] key = securityMgr.computeKey(getInitialPinField().getString());
        securityMgr.setKey(key);
        securityMgr.storeCredentials(getSecretField().getString());
        switchDisplayable(null, getMainForm());//GEN-LINE:|230-if|2|231-postAction
    // write post-action user code here
    } else {//GEN-LINE:|230-if|3|232-preAction
        // write pre-action user code here
        switchDisplayable(null, getSetCredentialsAlert());//GEN-LINE:|230-if|4|232-postAction
    // write post-action user code here
    }//GEN-LINE:|230-if|5|230-postIf
// enter post-if user code here
}//GEN-BEGIN:|230-if|6|
//</editor-fold>//GEN-END:|230-if|6|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand2 ">//GEN-BEGIN:|237-getter|0|237-preInit
/**
 * Returns an initiliazed instance of okCommand2 component.
 * @return the initialized component instance
 */
public Command getOkCommand2() {
    if (okCommand2 == null) {//GEN-END:|237-getter|0|237-preInit
        // write pre-init user code here
        okCommand2 = new Command("Ok", Command.OK, 0);//GEN-LINE:|237-getter|1|237-postInit
    // write post-init user code here
    }//GEN-BEGIN:|237-getter|2|
    return okCommand2;
}
//</editor-fold>//GEN-END:|237-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: setCredentialsAlert ">//GEN-BEGIN:|236-getter|0|236-preInit
/**
 * Returns an initiliazed instance of setCredentialsAlert component.
 * @return the initialized component instance
 */
public Alert getSetCredentialsAlert() {
    if (setCredentialsAlert == null) {//GEN-END:|236-getter|0|236-preInit
        // write pre-init user code here
        setCredentialsAlert = new Alert("alert", "You must enter a secret and a pin", null, null);//GEN-BEGIN:|236-getter|1|236-postInit
        setCredentialsAlert.addCommand(getOkCommand2());
        setCredentialsAlert.setCommandListener(this);
        setCredentialsAlert.setTimeout(Alert.FOREVER);//GEN-END:|236-getter|1|236-postInit
    // write post-init user code here
    }//GEN-BEGIN:|236-getter|2|
    return setCredentialsAlert;
}
//</editor-fold>//GEN-END:|236-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: reportCommand ">//GEN-BEGIN:|240-getter|0|240-preInit
/**
 * Returns an initiliazed instance of reportCommand component.
 * @return the initialized component instance
 */
public Command getReportCommand() {
    if (reportCommand == null) {//GEN-END:|240-getter|0|240-preInit
        // write pre-init user code here
        reportCommand = new Command("Report", "Report", Command.SCREEN, 0);//GEN-LINE:|240-getter|1|240-postInit
    // write post-init user code here
    }//GEN-BEGIN:|240-getter|2|
    return reportCommand;
}
//</editor-fold>//GEN-END:|240-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: okCommand5 ">//GEN-BEGIN:|260-getter|0|260-preInit
/**
 * Returns an initiliazed instance of okCommand5 component.
 * @return the initialized component instance
 */
public Command getOkCommand5() {
    if (okCommand5 == null) {//GEN-END:|260-getter|0|260-preInit
        // write pre-init user code here
        okCommand5 = new Command("Ok", Command.OK, 0);//GEN-LINE:|260-getter|1|260-postInit
    // write post-init user code here
    }//GEN-BEGIN:|260-getter|2|
    return okCommand5;
}
//</editor-fold>//GEN-END:|260-getter|2|







//<editor-fold defaultstate="collapsed" desc=" Generated Getter: reportForm ">//GEN-BEGIN:|257-getter|0|257-preInit
/**
 * Returns an initiliazed instance of reportForm component.
 * @return the initialized component instance
 */
public Form getReportForm() {
    if (reportForm == null) {//GEN-END:|257-getter|0|257-preInit
        // write pre-init user code here
        reportForm = new Form("", new Item[] { getImageItem() });//GEN-BEGIN:|257-getter|1|257-postInit
        reportForm.addCommand(getOkCommand5());
        reportForm.setCommandListener(this);//GEN-END:|257-getter|1|257-postInit
    // write post-init user code here
    }//GEN-BEGIN:|257-getter|2|
    return reportForm;
}
//</editor-fold>//GEN-END:|257-getter|2|

//<editor-fold defaultstate="collapsed" desc=" Generated Getter: imageItem ">//GEN-BEGIN:|258-getter|0|258-preInit
/**
 * Returns an initiliazed instance of imageItem component.
 * @return the initialized component instance
 */
public ImageItem getImageItem() {
    if (imageItem == null) {//GEN-END:|258-getter|0|258-preInit
        // write pre-init user code here
        imageItem = new ImageItem("Report", getReportImage(), ImageItem.LAYOUT_DEFAULT, "<Missing Image>", Item.PLAIN);//GEN-LINE:|258-getter|1|258-postInit
    // write post-init user code here
    }//GEN-BEGIN:|258-getter|2|
    return imageItem;
}
//</editor-fold>//GEN-END:|258-getter|2|

    private Image getReportImage() {
        String syncUrl = getSyncServer().getString();
        String reportUrl = syncUrl.substring(0, syncUrl.lastIndexOf('/')) +
                "/musicdb-ws/resources/report/images/rating?username=" +
                getUserName().getString();
        Client c = Client.create();
        WebResource r = c.resource(reportUrl);
        byte[] b = (byte[]) r.accept("image/jpeg").get(byte[].class, true);
        return Image.createImage(b, 0, b.length);
    }

    /**
     * Returns a display instance.
     * @return the display instance.
     */
    public Display getDisplay() {
        return Display.getDisplay(this);
    }

    /**
     * Exits MIDlet.
     */
    public void exitMIDlet() {
        switchDisplayable(null, null);
        destroyApp(true);
        notifyDestroyed();
    }

    /**
     * Called when MIDlet is started.
     * Checks whether the MIDlet have been already started and initialize/starts or resumes the MIDlet.
     */
    public void startApp() {
        if (midletPaused) {
            resumeMIDlet();
        } else {
            initialize();
            startMIDlet();
        }
        midletPaused = false;
    }

    /**
     * Called when MIDlet is paused.
     */
    public void pauseApp() {
        midletPaused = true;
    }

    /**
     * Called to signal the MIDlet to terminate.
     * @param unconditional if true, then the MIDlet has to be unconditionally terminated and all resources has to be released.
     */
    public void destroyApp(boolean unconditional) {
    }

    /*
     * Hack to return the selected sync type. 
     * NB won't allow modifying the generated code for the choice group, so 
     * I can't convert the strings to use the enum values
     */
    SyncType getSelectedSyncType() {
        String selection = syncType.getString(syncType.getSelectedIndex());

        if (selection.equals("Two-way sync")) {
            return SyncType.FAST_SYNC;
        } else if (selection.equals("Slow sync")) {
            return SyncType.SLOW_SYNC;
        } else if (selection.equals("One-way sync from client")) {
            return SyncType.ONE_WAY_CLIENT_SYNC;
        } else if (selection.equals("Refresh sync from client")) {
            return SyncType.BACKUP_SYNC;
        } else if (selection.equals("One-way sync from server")) {
            return SyncType.ONE_WAY_SERVER_SYNC;
        } else if (selection.equals("Refresh sync from server")) {
            return SyncType.RESTORE_SYNC;
        } else {
            // TODO: ERROR
            System.err.println("ERROR: syncType '" + selection + "' doesn't match, returning 'Slow sync'");
            return SyncType.SLOW_SYNC;
        }
    }

    /*
     * grab the data from the album form, create a new business object, and
     * then save it.
     */
    private void saveAlbum() {
        try {
            DateStringParser dateParser = new Iso8601Converter();

            Album a = new Album();
            a.setArtist(getArtistField().getString());
            a.setName(getNameField().getString());
            final String dateString = getDateField().getString();
            if (dateString != null && dateString.length() > 0) {
                Calendar c = dateParser.stringToCalendar(dateString, TimeZone.getDefault());
                // clear out the time portion - we only care about the date
                // this was causing problems during synchronization...
                c.set(Calendar.HOUR, 0);
                c.set(Calendar.HOUR_OF_DAY, 0);
                c.set(Calendar.MILLISECOND, 0);
                c.set(Calendar.MINUTE, 0);
                c.set(Calendar.SECOND, 0);
                a.setDatePublished(c != null ? c.getTime() : null);
            }
            a.setRating(Integer.parseInt(getRatingField().getString()));

            boStorage.writeBusinessObject(a);
        } catch (IOException ex) {
            System.err.println("midlet.saveAlbum");
            ex.printStackTrace();
        }
    }

    private String getElapsedTime() {
        long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        String seconds = String.valueOf(elapsedSeconds % 60);
        String minutes = String.valueOf(elapsedSeconds / 60);
        return minutes + "m " + seconds + "s";
    }

    private String getTitle() {
        return "SGMP JDBC Client - 1.1_01 FCS b01";
    }

    private void logResults(SyncResults syncResults) {
        System.out.println("CLIENT -> SERVER");
        System.out.println("Added   :" + syncResults.getClientAdditions());
        logItems(syncResults.listClientAdditions());
        System.out.println("Updated :" + syncResults.getClientUpdates());
        logItems(syncResults.listClientUpdates());
        System.out.println("Deleted :" + syncResults.getClientDeletions());
        logItems(syncResults.listClientDeletions());
        System.out.println("SERVER -> CLIENT");
        System.out.println("Added   :" + syncResults.getServerAdditions());
        logItems(syncResults.listServerAdditions());
        System.out.println("Updated :" + syncResults.getServerUpdates());
        logItems(syncResults.listServerUpdates());
        System.out.println("Deleted :" + syncResults.getServerDeletions());
        logItems(syncResults.listServerDeletions());
    }

    private void logItems(Vector items) {
        if (items == null || items.isEmpty()) {
            System.out.println("\t\t<empty>");
        } else {
            for (int i = 0; i < items.size(); i++) {
                System.out.println("\t\t" + (String) items.elementAt(i));
            }
        }
    }
}
