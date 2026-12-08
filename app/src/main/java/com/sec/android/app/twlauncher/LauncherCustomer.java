package com.sec.android.app.twlauncher;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.widget.ImageView;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.StringTokenizer;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/* JADX INFO: loaded from: classes.dex */
public class LauncherCustomer {
    private static final String CUSTOMER_PATH = "/system/csc/";
    private static final String CUSTOMER_XML = "customer.xml";
    private static final String DEBUG_TAG = "LauncherCustomer";
    private static final String KEY_WALLPAPER = "wallpaper";
    private static final String PREF_CUSTOMER = "launcherCustomer";
    private static final String STR_DEFAULT_PATH = "/system/wallpaper/default_wallpaper/default_wallpaper.jpg";
    private static final String STR_IMAGE_PATH = "/system/wallpaper/drawable/";
    private static final String TABLE_FAVORITES = "favorites";
    private static final String TAG_APPWIDGET = "appwidget";
    private static final String TAG_CLOCK = "clock";
    private static final String TAG_DISPLAY = "Settings.Main.Display";
    private static final String TAG_FAVORITE = "favorite";
    private static final String TAG_FAVORITES = "favorites";
    private static final String TAG_FAVOR_CNAME = "className";
    private static final String TAG_FAVOR_PNAME = "packageName";
    private static final String TAG_FAVOR_SCREEN = "screen";
    private static final String TAG_FAVOR_SPANX = "launcher_spanX";
    private static final String TAG_FAVOR_SPANY = "launcher_spanY";
    private static final String TAG_FAVOR_TYPE = "favorite_type";
    private static final String TAG_FAVOR_X = "launcher_x";
    private static final String TAG_FAVOR_Y = "launcher_y";
    private static final String TAG_LAUNCHER = "Launcher";
    private static final String TAG_SAMSUNGAPPWIDGET = "samsungappwidget";
    private static final String TAG_SEARCH = "search";
    private static final String TAG_WALLPAPER = "Wallpaper";
    private static int mCustomerCount;
    private static NodeList mCustomerList;
    private static Node mCustomerNode;
    private static Document mDoc;
    private static Node mRoot;
    private static LauncherCustomer sInstance = new LauncherCustomer();

    private LauncherCustomer() {
        loadXMLFile(CUSTOMER_XML, 0);
    }

    public static LauncherCustomer getInstance(String fileName, int mode) {
        if (fileName == null) {
            sInstance.loadXMLFile(CUSTOMER_XML, mode);
        } else {
            sInstance.loadXMLFile(fileName, mode);
        }
        return sInstance;
    }

    private void loadXMLFile(String fileName, int mode) {
        try {
            initLauncherCustomer();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            mDoc = builder.parse(new File(CUSTOMER_PATH + fileName));
            mRoot = mDoc.getDocumentElement();
            setLauncherCustomer(mode);
        } catch (IOException ex) {
            Log.e(DEBUG_TAG, "IOException: " + ex);
        } catch (ParserConfigurationException ex2) {
            Log.e(DEBUG_TAG, "ParserConfigurationException:" + ex2);
        } catch (SAXException ex3) {
            Log.e(DEBUG_TAG, "SAXException: " + ex3);
        }
    }

    private Node getTagNode(String tagFullName) {
        if (mRoot == null) {
            return null;
        }
        Node node = mRoot;
        StringTokenizer tokenizer = new StringTokenizer(tagFullName, ".");
        while (tokenizer.hasMoreTokens()) {
            String tagName = tokenizer.nextToken();
            if (node == null) {
                return null;
            }
            node = getTagNode(node, tagName);
        }
        return node;
    }

    private Node getTagNode(Node parent, String tagName) {
        NodeList children = parent.getChildNodes();
        if (children != null) {
            int n = children.getLength();
            for (int i = 0; i < n; i++) {
                Node child = children.item(i);
                if (tagName.equals(child.getNodeName())) {
                    return child;
                }
            }
        }
        return null;
    }

    private NodeList getTagList(Node parent, String name) {
        if (mDoc == null || parent == null) {
            return null;
        }
        Element list = mDoc.createElement(parent.getNodeName());
        NodeList children = parent.getChildNodes();
        if (children != null) {
            int n = children.getLength();
            for (int i = 0; i < n; i++) {
                Node child = children.item(i);
                if (child.getNodeName().equals(name)) {
                    list.appendChild(child);
                }
            }
        }
        return list.getChildNodes();
    }

    private String getTagValue(Node node) {
        if (node == null) {
            return null;
        }
        return node.getFirstChild().getNodeValue();
    }

    private int getTagCount(NodeList list) {
        if (list == null) {
            return 0;
        }
        int count = list.getLength();
        return count;
    }

    private void initLauncherCustomer() {
        mCustomerNode = null;
        mCustomerList = null;
        mCustomerCount = 0;
    }

    private void setLauncherCustomer(int mode) {
        if (mode == 0) {
            mCustomerNode = getTagNode(TAG_DISPLAY);
            mCustomerList = getTagList(mCustomerNode, TAG_WALLPAPER);
            mCustomerCount = getTagCount(mCustomerList);
        } else if (mode == 1) {
            mCustomerNode = getTagNode(TAG_LAUNCHER);
            mCustomerList = getTagList(mCustomerNode, "favorites");
            mCustomerCount = getTagCount(mCustomerList);
        }
    }

    private String getAttribute(int index) {
        if (mCustomerList == null || mCustomerList.getLength() <= index) {
            return null;
        }
        Element list = (Element) mCustomerList.item(index);
        Element attr = (Element) list.getElementsByTagName(TAG_WALLPAPER).item(0);
        return attr.getAttribute("src");
    }

    private String getCustomerWallpaer(int index, int mode) {
        String strAttr = getAttribute(index);
        if (strAttr == null) {
            return null;
        }
        String[] strSlash = strAttr.split("/");
        int cntSlash = strSlash.length - 1;
        if (strSlash[cntSlash] == null) {
            return null;
        }
        if (mode == 0) {
            String[] strDots = strSlash[cntSlash].split("[.]");
            if (strDots[0] == null || strDots[1] == null) {
                return null;
            }
            String wallpaper = strDots[0] + "_small." + strDots[1];
            return wallpaper;
        }
        if (mode != 1) {
            return null;
        }
        String wallpaper2 = strSlash[cntSlash];
        return wallpaper2;
    }

    public int getCustomerCount() {
        return mCustomerCount;
    }

    private String getImageCustomerWallpaper(int position, int mode) {
        String imagePath;
        if (mCustomerCount <= position) {
            return null;
        }
        if (mode == 2) {
            imagePath = STR_DEFAULT_PATH;
        } else {
            imagePath = STR_IMAGE_PATH + getCustomerWallpaer(position, mode);
        }
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            return null;
        }
        Log.d(DEBUG_TAG, "position: " + position + " ," + imageFile.getPath());
        return imageFile.getPath();
    }

    public void addCustomerWallpaper(ArrayList<Integer> mImages, ArrayList<Integer> mThumbs) {
        int res = R.drawable.homescreen_menu_press;
        for (int i = 0; i < mCustomerCount; i++) {
            int res2 = res + 1;
            mImages.add(Integer.valueOf(res));
            res = res2 + 1;
            mThumbs.add(Integer.valueOf(res2));
        }
    }

    public void setCustomerWallpaper(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREF_CUSTOMER, 0);
        int loadCSC = preferences.getInt(KEY_WALLPAPER, 0);
        String imgPath = getImageCustomerWallpaper(0, 2);
        if (loadCSC == 0 && imgPath != null) {
            try {
                WallpaperManager wpm = (WallpaperManager) context.getSystemService(KEY_WALLPAPER);
                FileInputStream fileInputStream = new FileInputStream(imgPath);
                wpm.setStream(fileInputStream);
                fileInputStream.close();
            } catch (IOException e) {
                Log.d(DEBUG_TAG, "Failed to set wallpaper: " + e);
            }
            SharedPreferences.Editor editor = preferences.edit();
            editor.putInt(KEY_WALLPAPER, 1);
            editor.commit();
        }
    }

    public void setCustomerWallpaper(WallpaperManager wpm, int resid, int position) throws IOException {
        String imgPath = getImageCustomerWallpaper(position, 1);
        if (imgPath == null) {
            wpm.setResource(resid);
            return;
        }
        FileInputStream fileInputStream = new FileInputStream(imgPath);
        wpm.setStream(fileInputStream);
        fileInputStream.close();
    }

    public Bitmap getBitmapCustomerWallpaper(Resources res, int resid, int position, BitmapFactory.Options options) {
        String imgPath = getImageCustomerWallpaper(position, 1);
        return imgPath == null ? BitmapFactory.decodeResource(res, resid, options) : BitmapFactory.decodeFile(imgPath, options);
    }

    public void setThumbCustomerWallpaper(ImageView image, int resid, int position) {
        String imgPath = getImageCustomerWallpaper(position, 0);
        if (imgPath == null) {
            image.setImageResource(resid);
        } else {
            Bitmap bm = BitmapFactory.decodeFile(imgPath);
            image.setImageBitmap(bm);
        }
    }

    public String getCustomerFavoriteInfo(int i, String tagName) {
        Node node = mCustomerList.item(i);
        if (node == null) {
            return null;
        }
        return getTagValue(getTagNode(node, tagName));
    }

    public void getCustomerFavoriteInfo(int i, String[] favoritesInfo) {
        Node node = mCustomerList.item(i);
        if (node != null) {
            favoritesInfo[0] = getTagValue(getTagNode(node, TAG_FAVOR_TYPE));
            favoritesInfo[1] = getTagValue(getTagNode(node, "packageName"));
            favoritesInfo[2] = getTagValue(getTagNode(node, "className"));
            favoritesInfo[3] = getTagValue(getTagNode(node, TAG_FAVOR_SCREEN));
            favoritesInfo[4] = getTagValue(getTagNode(node, TAG_FAVOR_X));
            favoritesInfo[5] = getTagValue(getTagNode(node, TAG_FAVOR_Y));
            favoritesInfo[6] = getTagValue(getTagNode(node, TAG_FAVOR_SPANX));
            favoritesInfo[7] = getTagValue(getTagNode(node, TAG_FAVOR_SPANY));
        }
    }
}
