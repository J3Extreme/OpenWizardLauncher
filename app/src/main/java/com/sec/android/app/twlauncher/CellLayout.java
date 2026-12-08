package com.sec.android.app.twlauncher;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.ContextMenu;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewDebug;
import android.view.ViewGroup;
import java.lang.reflect.Array;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class CellLayout extends ViewGroup {
    private int mActualCellHeight;
    private int mActualCellWidth;
    private int mCellHeight;
    private final CellInfo mCellInfo;
    private int mCellWidth;
    int[] mCellXY;
    private boolean mDirtyTag;
    private RectF mDragRect;
    private int mHeightGap;
    private boolean mLastDownOnOccupiedCell;
    private int mLongAxisCells;
    private int mLongAxisEndPadding;
    private int mLongAxisStartPadding;
    boolean[][] mOccupied;
    private boolean mPortrait;
    private final Rect mRect;
    private int mShortAxisCells;
    private int mShortAxisEndPadding;
    private int mShortAxisStartPadding;
    private final WallpaperManager mWallpaperManager;
    private int mWidthGap;

    public CellLayout(Context context) {
        this(context, null);
    }

    public CellLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CellLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mRect = new Rect();
        this.mCellInfo = new CellInfo();
        this.mCellXY = new int[2];
        this.mDragRect = new RectF();
        this.mLastDownOnOccupiedCell = false;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.CellLayout, defStyle, 0);
        this.mCellWidth = a.getDimensionPixelSize(R.styleable.CellLayout_cellWidth, 10);
        this.mCellHeight = a.getDimensionPixelSize(R.styleable.CellLayout_cellHeight, 10);
        this.mLongAxisStartPadding = a.getDimensionPixelSize(R.styleable.CellLayout_longAxisStartPadding, 10);
        this.mLongAxisEndPadding = a.getDimensionPixelSize(R.styleable.CellLayout_longAxisEndPadding, 10);
        this.mShortAxisStartPadding = a.getDimensionPixelSize(R.styleable.CellLayout_shortAxisStartPadding, 10);
        this.mShortAxisEndPadding = a.getDimensionPixelSize(R.styleable.CellLayout_shortAxisEndPadding, 10);
        this.mShortAxisCells = a.getInt(R.styleable.CellLayout_shortAxisCells, 4);
        this.mLongAxisCells = a.getInt(R.styleable.CellLayout_longAxisCells, 4);
        a.recycle();
        android.content.SharedPreferences prefs = context.getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
        int userCols = prefs.getInt(OpenWizardSettings.KEY_GRID_COLUMNS, -1);
        int userRows = prefs.getInt(OpenWizardSettings.KEY_GRID_ROWS, -1);
        if (userCols > 0) this.mShortAxisCells = userCols;
        if (userRows > 0) this.mLongAxisCells = userRows;
        setAlwaysDrawnWithCacheEnabled(false);
        if (this.mOccupied == null) {
            if (this.mPortrait) {
                this.mOccupied = new boolean[this.mShortAxisCells][this.mLongAxisCells];
            } else {
                this.mOccupied = new boolean[this.mLongAxisCells][this.mShortAxisCells];
            }
        }
        this.mWallpaperManager = WallpaperManager.getInstance(context);
        this.mActualCellWidth = context.getResources().getDimensionPixelSize(R.dimen.cell_width);
        this.mActualCellHeight = context.getResources().getDimensionPixelSize(R.dimen.cell_height);
    }

    @Override // android.view.View
    public void cancelLongPress() {
        super.cancelLongPress();
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            child.cancelLongPress();
        }
    }

    int getCountX() {
        return this.mPortrait ? this.mShortAxisCells : this.mLongAxisCells;
    }

    int getCountY() {
        return this.mPortrait ? this.mLongAxisCells : this.mShortAxisCells;
    }

    public void setGridSize(int shortAxisCells, int longAxisCells) {
        this.mShortAxisCells = shortAxisCells;
        this.mLongAxisCells = longAxisCells;
        if (this.mPortrait) {
            this.mOccupied = new boolean[this.mShortAxisCells][this.mLongAxisCells];
        } else {
            this.mOccupied = new boolean[this.mLongAxisCells][this.mShortAxisCells];
        }
        requestLayout();
        invalidate();
    }

    @Override // android.view.ViewGroup
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        LayoutParams cellParams = (LayoutParams) params;
        cellParams.regenerateId = true;
        super.addView(child, index, params);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public void requestChildFocus(View child, View focused) {
        super.requestChildFocus(child, focused);
        if (child != null) {
            Rect r = new Rect();
            child.getDrawingRect(r);
            requestRectangleOnScreen(r);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mCellInfo.screen = ((ViewGroup) getParent()).indexOfChild(this);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        CellInfo cellInfo = this.mCellInfo;
        if (action == 0) {
            Rect frame = this.mRect;
            int x = ((int) ev.getX()) + getScrollX();
            int y = ((int) ev.getY()) + getScrollY();
            int count = getChildCount();
            boolean found = false;
            for (int i = count - 1; i >= 0; i--) {
                View child = getChildAt(i);
                if (child.getVisibility() == 0 || child.getAnimation() != null) {
                    child.getHitRect(frame);
                    if (frame.contains(x, y)) {
                        LayoutParams lp = (LayoutParams) child.getLayoutParams();
                        cellInfo.cell = child;
                        cellInfo.cellX = lp.cellX;
                        cellInfo.cellY = lp.cellY;
                        cellInfo.spanX = lp.cellHSpan;
                        cellInfo.spanY = lp.cellVSpan;
                        cellInfo.valid = true;
                        found = true;
                        this.mDirtyTag = false;
                        break;
                    }
                }
            }
            if (!found) {
                int[] cellXY = this.mCellXY;
                pointToCellExact(x, y, cellXY);
                boolean portrait = this.mPortrait;
                int xCount = portrait ? this.mShortAxisCells : this.mLongAxisCells;
                int yCount = portrait ? this.mLongAxisCells : this.mShortAxisCells;
                findOccupiedCells(xCount, yCount, this.mOccupied, null);
                boolean[][] occupied = this.mOccupied;
                cellInfo.cell = null;
                cellInfo.cellX = cellXY[0];
                cellInfo.cellY = cellXY[1];
                cellInfo.spanX = 1;
                cellInfo.spanY = 1;
                boolean isOccupied = cellXY[0] >= 0 && cellXY[1] >= 0 && cellXY[0] < occupied.length && cellXY[1] < occupied[cellXY[0]].length && occupied[cellXY[0]][cellXY[1]];
                cellInfo.valid = cellXY[0] >= 0 && cellXY[1] >= 0 && cellXY[0] < xCount && cellXY[1] < yCount && !isOccupied;
                this.mDirtyTag = true;
            }
            setTag(cellInfo);
            return false;
        }
        if (action == 1) {
            cellInfo.cell = null;
            cellInfo.cellX = -1;
            cellInfo.cellY = -1;
            cellInfo.spanX = 0;
            cellInfo.spanY = 0;
            cellInfo.valid = false;
            this.mDirtyTag = false;
            setTag(cellInfo);
            return false;
        }
        return false;
    }

    @Override // android.view.View
    public CellInfo getTag() {
        CellInfo info = (CellInfo) super.getTag();
        if (this.mDirtyTag && info.valid) {
            boolean portrait = this.mPortrait;
            int xCount = portrait ? this.mShortAxisCells : this.mLongAxisCells;
            int yCount = portrait ? this.mLongAxisCells : this.mShortAxisCells;
            findOccupiedCells(xCount, yCount, this.mOccupied, null);
            boolean[][] occupied = this.mOccupied;
            findIntersectingVacantCells(info, info.cellX, info.cellY, xCount, yCount, occupied);
            this.mDirtyTag = false;
        }
        return info;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void findIntersectingVacantCells(CellInfo cellInfo, int x, int y, int xCount, int yCount, boolean[][] occupied) {
        cellInfo.maxVacantSpanX = Integer.MIN_VALUE;
        cellInfo.maxVacantSpanXSpanY = Integer.MIN_VALUE;
        cellInfo.maxVacantSpanY = Integer.MIN_VALUE;
        cellInfo.maxVacantSpanYSpanX = Integer.MIN_VALUE;
        cellInfo.clearVacantCells();
        if (x >= 0 && x < occupied.length && y >= 0 && y < occupied[x].length && !occupied[x][y]) {
            cellInfo.current.set(x, y, x, y);
            findVacantCell(cellInfo.current, xCount, yCount, occupied, cellInfo);
        }
    }

    private static void findVacantCell(Rect current, int xCount, int yCount, boolean[][] occupied, CellInfo cellInfo) {
        addVacantCell(current, cellInfo);
        if (current.left > 0 && isColumnEmpty(current.left - 1, current.top, current.bottom, occupied)) {
            current.left--;
            findVacantCell(current, xCount, yCount, occupied, cellInfo);
            current.left++;
        }
        if (current.right < xCount - 1 && isColumnEmpty(current.right + 1, current.top, current.bottom, occupied)) {
            current.right++;
            findVacantCell(current, xCount, yCount, occupied, cellInfo);
            current.right--;
        }
        if (current.top > 0 && isRowEmpty(current.top - 1, current.left, current.right, occupied)) {
            current.top--;
            findVacantCell(current, xCount, yCount, occupied, cellInfo);
            current.top++;
        }
        if (current.bottom < yCount - 1 && isRowEmpty(current.bottom + 1, current.left, current.right, occupied)) {
            current.bottom++;
            findVacantCell(current, xCount, yCount, occupied, cellInfo);
            current.bottom--;
        }
    }

    private static void addVacantCell(Rect current, CellInfo cellInfo) {
        CellInfo.VacantCell cell = CellInfo.VacantCell.acquire();
        cell.cellX = current.left;
        cell.cellY = current.top;
        cell.spanX = (current.right - current.left) + 1;
        cell.spanY = (current.bottom - current.top) + 1;
        if (cell.spanX > cellInfo.maxVacantSpanX) {
            cellInfo.maxVacantSpanX = cell.spanX;
            cellInfo.maxVacantSpanXSpanY = cell.spanY;
        }
        if (cell.spanY > cellInfo.maxVacantSpanY) {
            cellInfo.maxVacantSpanY = cell.spanY;
            cellInfo.maxVacantSpanYSpanX = cell.spanX;
        }
        cellInfo.vacantCells.add(cell);
    }

    private static boolean isColumnEmpty(int x, int top, int bottom, boolean[][] occupied) {
        if (x < 0 || x >= occupied.length) return false;
        for (int y = top; y <= bottom; y++) {
            if (y < 0 || y >= occupied[x].length || occupied[x][y]) {
                return false;
            }
        }
        return true;
    }

    private static boolean isRowEmpty(int y, int left, int right, boolean[][] occupied) {
        for (int x = left; x <= right; x++) {
            if (x < 0 || x >= occupied.length || y < 0 || y >= occupied[x].length || occupied[x][y]) {
                return false;
            }
        }
        return true;
    }

    CellInfo findAllVacantCells(boolean[] occupiedCells, View ignoreView) {
        boolean portrait = this.mPortrait;
        int xCount = portrait ? this.mShortAxisCells : this.mLongAxisCells;
        int yCount = portrait ? this.mLongAxisCells : this.mShortAxisCells;
        findOccupiedCells(xCount, yCount, this.mOccupied, ignoreView);
        boolean[][] occupied = this.mOccupied;
        if (occupiedCells != null) {
            for (int y = 0; y < yCount && y < occupied[0].length; y++) {
                for (int x = 0; x < xCount && x < occupied.length; x++) {
                    if ((y * xCount) + x < occupiedCells.length) {
                        occupied[x][y] = occupiedCells[(y * xCount) + x];
                    }
                }
            }
        }
        return findAllVacantCellsFromOccupied(occupied, xCount, yCount);
    }

    CellInfo findAllVacantCellsFromOccupied(boolean[][] occupied, int xCount, int yCount) {
        CellInfo cellInfo = new CellInfo();
        cellInfo.cellX = -1;
        cellInfo.cellY = -1;
        cellInfo.spanY = 0;
        cellInfo.spanX = 0;
        cellInfo.maxVacantSpanX = Integer.MIN_VALUE;
        cellInfo.maxVacantSpanXSpanY = Integer.MIN_VALUE;
        cellInfo.maxVacantSpanY = Integer.MIN_VALUE;
        cellInfo.maxVacantSpanYSpanX = Integer.MIN_VALUE;
        cellInfo.screen = this.mCellInfo.screen;
        Rect current = cellInfo.current;
        for (int x = 0; x < xCount && x < occupied.length; x++) {
            for (int y = 0; y < yCount && y < occupied[x].length; y++) {
                if (!occupied[x][y]) {
                    current.set(x, y, x, y);
                    findVacantCell(current, xCount, yCount, occupied, cellInfo);
                    occupied[x][y] = true;
                }
            }
        }
        cellInfo.valid = cellInfo.vacantCells.size() > 0;
        return cellInfo;
    }

    void pointToCellExact(int x, int y, int[] result) {
        boolean portrait = this.mPortrait;
        int hStartPadding = portrait ? this.mShortAxisStartPadding : this.mLongAxisStartPadding;
        int vStartPadding = portrait ? this.mLongAxisStartPadding : this.mShortAxisStartPadding;
        result[0] = (x - hStartPadding) / (this.mCellWidth + this.mWidthGap);
        result[1] = (y - vStartPadding) / (this.mCellHeight + this.mHeightGap);
        int xAxis = portrait ? this.mShortAxisCells : this.mLongAxisCells;
        int yAxis = portrait ? this.mLongAxisCells : this.mShortAxisCells;
        if (result[0] < 0) {
            result[0] = 0;
        }
        if (result[0] >= xAxis) {
            result[0] = xAxis - 1;
        }
        if (result[1] < 0) {
            result[1] = 0;
        }
        if (result[1] >= yAxis) {
            result[1] = yAxis - 1;
        }
    }

    void cellToPoint(int cellX, int cellY, int[] result) {
        boolean portrait = this.mPortrait;
        int hStartPadding = portrait ? this.mShortAxisStartPadding : this.mLongAxisStartPadding;
        int vStartPadding = portrait ? this.mLongAxisStartPadding : this.mShortAxisStartPadding;
        result[0] = ((this.mCellWidth + this.mWidthGap) * cellX) + hStartPadding;
        result[1] = ((this.mCellHeight + this.mHeightGap) * cellY) + vStartPadding;
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthSpecMode = View.MeasureSpec.getMode(widthMeasureSpec);
        int widthSpecSize = View.MeasureSpec.getSize(widthMeasureSpec);
        int heightSpecMode = View.MeasureSpec.getMode(heightMeasureSpec);
        int heightSpecSize = View.MeasureSpec.getSize(heightMeasureSpec);
        if (widthSpecMode == 0 || heightSpecMode == 0) {
            throw new RuntimeException("CellLayout cannot have UNSPECIFIED dimensions");
        }
        int shortAxisCells = this.mShortAxisCells;
        int longAxisCells = this.mLongAxisCells;
        int longAxisStartPadding = this.mLongAxisStartPadding;
        int longAxisEndPadding = this.mLongAxisEndPadding;
        int shortAxisStartPadding = this.mShortAxisStartPadding;
        int shortAxisEndPadding = this.mShortAxisEndPadding;
        this.mPortrait = heightSpecSize > widthSpecSize;
        if (this.mPortrait) {
            int hSpace = (widthSpecSize - shortAxisStartPadding) - shortAxisEndPadding;
            int vSpace = (heightSpecSize - longAxisStartPadding) - longAxisEndPadding;
            this.mCellWidth = Math.max(1, hSpace / shortAxisCells);
            this.mCellHeight = Math.max(1, vSpace / longAxisCells);
        } else {
            int hSpace = (widthSpecSize - longAxisStartPadding) - longAxisEndPadding;
            int vSpace = (heightSpecSize - shortAxisStartPadding) - shortAxisEndPadding;
            this.mCellWidth = Math.max(1, hSpace / longAxisCells);
            this.mCellHeight = Math.max(1, vSpace / shortAxisCells);
        }
        int cellWidth = this.mCellWidth;
        int cellHeight = this.mCellHeight;
        this.mWidthGap = 0;
        this.mHeightGap = 0;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            LayoutParams lp = (LayoutParams) child.getLayoutParams();
            if (this.mPortrait) {
                lp.setup(cellWidth, cellHeight, this.mWidthGap, this.mHeightGap, shortAxisStartPadding, longAxisStartPadding);
            } else {
                lp.setup(cellWidth, cellHeight, this.mWidthGap, this.mHeightGap, longAxisStartPadding, shortAxisStartPadding);
            }
            if (lp.regenerateId) {
                child.setId(((getId() & 255) << 16) | ((lp.cellX & 255) << 8) | (lp.cellY & 255));
                lp.regenerateId = false;
            }
            int childWidthMeasureSpec = View.MeasureSpec.makeMeasureSpec(lp.width, 1073741824);
            int childheightMeasureSpec = View.MeasureSpec.makeMeasureSpec(lp.height, 1073741824);
            child.measure(childWidthMeasureSpec, childheightMeasureSpec);
        }
        setMeasuredDimension(widthSpecSize, heightSpecSize);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() != 8) {
                LayoutParams lp = (LayoutParams) child.getLayoutParams();
                int childLeft = lp.x;
                int childTop = lp.y;
                child.layout(childLeft, childTop, lp.width + childLeft, lp.height + childTop);
                if (lp.dropped) {
                    lp.dropped = false;
                    this.mWallpaperManager.sendWallpaperCommand(getWindowToken(), "android.home.drop", (lp.width / 2) + childLeft, (lp.height / 2) + childTop, 0, null);
                }
            }
        }
    }

    @Override // android.view.ViewGroup
    protected void setChildrenDrawingCacheEnabled(boolean enabled) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View view = getChildAt(i);
            view.setDrawingCacheEnabled(enabled);
            view.buildDrawingCache(true);
        }
    }

    @Override // android.view.ViewGroup
    protected void setChildrenDrawnWithCacheEnabled(boolean enabled) {
        super.setChildrenDrawnWithCacheEnabled(enabled);
    }

    int[] findNearestVacantArea(int pixelX, int pixelY, int spanX, int spanY, CellInfo vacantCells, int[] recycle) {
        int[] bestXY = recycle != null ? recycle : new int[2];
        int[] cellXY = this.mCellXY;
        double bestDistance = Double.MAX_VALUE;
        if (!vacantCells.valid) {
            return null;
        }
        int size = vacantCells.vacantCells.size();
        for (int i = 0; i < size; i++) {
            CellInfo.VacantCell cell = vacantCells.vacantCells.get(i);
            if (cell.spanX == spanX && cell.spanY == spanY) {
                cellToPoint(cell.cellX, cell.cellY, cellXY);
                double distance = Math.sqrt(Math.pow(cellXY[0] - pixelX, 2.0d) + Math.pow(cellXY[1] - pixelY, 2.0d));
                if (distance <= bestDistance) {
                    bestDistance = distance;
                    bestXY[0] = cell.cellX;
                    bestXY[1] = cell.cellY;
                }
            }
        }
        if (bestDistance < Double.MAX_VALUE) {
            return bestXY;
        }
        return null;
    }

    void onDropChild(View child, int[] targetXY) {
        if (child != null) {
            LayoutParams lp = (LayoutParams) child.getLayoutParams();
            lp.cellX = targetXY[0];
            lp.cellY = targetXY[1];
            lp.isDragging = false;
            lp.dropped = true;
            this.mDragRect.setEmpty();
            child.requestLayout();
            invalidate();
        }
    }

    void onDropAborted(View child) {
        if (child != null) {
            ((LayoutParams) child.getLayoutParams()).isDragging = false;
            invalidate();
        }
        this.mDragRect.setEmpty();
    }

    void onDragChild(View child) {
        LayoutParams lp = (LayoutParams) child.getLayoutParams();
        lp.isDragging = true;
        this.mDragRect.setEmpty();
    }

    public int[] rectToCell(int width, int height) {
        int actualWidth = this.mActualCellWidth;
        int actualHeight = this.mActualCellHeight;
        int smallerSize = Math.min(actualWidth, actualHeight);
        int spanX = (width + smallerSize) / smallerSize;
        int spanY = (height + smallerSize) / smallerSize;
        return new int[]{spanX, spanY};
    }

    public int[] rectToCell2(int width, int height) {
        int actualWidth = this.mActualCellWidth;
        int actualHeight = this.mActualCellHeight;
        int spanX = width % actualWidth != 0 ? (width / actualWidth) + 1 : width / actualWidth;
        int spanY = height % actualHeight != 0 ? (height / actualHeight) + 1 : height / actualHeight;
        if (spanX > this.mShortAxisCells) {
            spanX = this.mShortAxisCells;
        }
        if (spanY > this.mLongAxisCells) {
            spanY = this.mLongAxisCells;
        }
        return new int[]{spanX, spanY};
    }

    public boolean getVacantCell(int[] vacant, int spanX, int spanY) {
        boolean portrait = this.mPortrait;
        int xCount = portrait ? this.mShortAxisCells : this.mLongAxisCells;
        int yCount = portrait ? this.mLongAxisCells : this.mShortAxisCells;
        boolean[][] occupied = this.mOccupied;
        findOccupiedCells(xCount, yCount, occupied, null);
        return findVacantCell(vacant, spanX, spanY, xCount, yCount, occupied);
    }

    static boolean findVacantCell(int[] vacant, int spanX, int spanY, int xCount, int yCount, boolean[][] occupied) {
        for (int x = 0; x < xCount && x < occupied.length; x++) {
            for (int y = 0; y < yCount && y < occupied[x].length; y++) {
                boolean available = !occupied[x][y];
                for (int i = x; i < (x + spanX) - 1 && i < xCount && i < occupied.length; i++) {
                    for (int j = y; j < (y + spanY) - 1 && j < yCount && j < occupied[i].length; j++) {
                        available = available && !occupied[i][j];
                        if (!available) {
                            break;
                        }
                    }
                }
                if (available) {
                    vacant[0] = x;
                    vacant[1] = y;
                    return true;
                }
            }
        }
        return false;
    }

    boolean[] getOccupiedCells() {
        boolean portrait = this.mPortrait;
        int xCount = portrait ? this.mShortAxisCells : this.mLongAxisCells;
        int yCount = portrait ? this.mLongAxisCells : this.mShortAxisCells;
        findOccupiedCells(xCount, yCount, this.mOccupied, null);
        boolean[][] occupied = this.mOccupied;
        boolean[] flat = new boolean[xCount * yCount];
        for (int y = 0; y < yCount; y++) {
            for (int x = 0; x < xCount; x++) {
                if (x < occupied.length && y < occupied[x].length) {
                    flat[(y * xCount) + x] = occupied[x][y];
                }
            }
        }
        return flat;
    }

    private void findOccupiedCells(int xCount, int yCount, boolean[][] occupied, View ignoreView) {
        if (occupied == null || occupied.length < xCount || (occupied.length > 0 && occupied[0].length < yCount)) {
            occupied = new boolean[xCount][yCount];
            this.mOccupied = occupied;
        }
        for (int x = 0; x < xCount && x < occupied.length; x++) {
            for (int y = 0; y < yCount && y < occupied[x].length; y++) {
                occupied[x][y] = false;
            }
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (!(child instanceof Folder) && child != ignoreView) {
                LayoutParams lp = (LayoutParams) child.getLayoutParams();
                for (int x2 = lp.cellX; x2 < lp.cellX + lp.cellHSpan && x2 < xCount && x2 < occupied.length; x2++) {
                    if (x2 >= 0) {
                        for (int y2 = lp.cellY; y2 < lp.cellY + lp.cellVSpan && y2 < yCount && y2 < occupied[x2].length; y2++) {
                            if (y2 >= 0) {
                                occupied[x2][y2] = true;
                            }
                        }
                    }
                }
            }
        }
    }

    @Override // android.view.ViewGroup
    public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new LayoutParams(getContext(), attrs);
    }

    @Override // android.view.ViewGroup
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof LayoutParams;
    }

    @Override // android.view.ViewGroup
    protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        return new LayoutParams(p);
    }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {

        @ViewDebug.ExportedProperty
        public int cellHSpan;

        @ViewDebug.ExportedProperty
        public int cellVSpan;

        @ViewDebug.ExportedProperty
        public int cellX;

        @ViewDebug.ExportedProperty
        public int cellY;
        boolean dropped;
        public boolean isDragging;
        boolean regenerateId;

        @ViewDebug.ExportedProperty
        int x;

        @ViewDebug.ExportedProperty
        int y;

        public LayoutParams(Context c, AttributeSet attrs) {
            super(c, attrs);
            this.cellHSpan = 1;
            this.cellVSpan = 1;
        }

        public LayoutParams(ViewGroup.LayoutParams source) {
            super(source);
            this.cellHSpan = 1;
            this.cellVSpan = 1;
        }

        public LayoutParams(int cellX, int cellY, int cellHSpan, int cellVSpan) {
            super(-1, -1);
            this.cellX = cellX;
            this.cellY = cellY;
            this.cellHSpan = cellHSpan;
            this.cellVSpan = cellVSpan;
        }

        public void setup(int cellWidth, int cellHeight, int widthGap, int heightGap, int hStartPadding, int vStartPadding) {
            int myCellHSpan = this.cellHSpan;
            int myCellVSpan = this.cellVSpan;
            int myCellX = this.cellX;
            int myCellY = this.cellY;
            ((ViewGroup.LayoutParams) this).width = (((myCellHSpan * cellWidth) + ((myCellHSpan - 1) * widthGap)) - ((ViewGroup.MarginLayoutParams) this).leftMargin) - ((ViewGroup.MarginLayoutParams) this).rightMargin;
            ((ViewGroup.LayoutParams) this).height = (((myCellVSpan * cellHeight) + ((myCellVSpan - 1) * heightGap)) - ((ViewGroup.MarginLayoutParams) this).topMargin) - ((ViewGroup.MarginLayoutParams) this).bottomMargin;
            this.x = ((cellWidth + widthGap) * myCellX) + hStartPadding + ((ViewGroup.MarginLayoutParams) this).leftMargin;
            this.y = ((cellHeight + heightGap) * myCellY) + vStartPadding + ((ViewGroup.MarginLayoutParams) this).topMargin;
        }
    }

    static final class CellInfo implements ContextMenu.ContextMenuInfo {
        View cell;
        int cellX;
        int cellY;
        int maxVacantSpanX;
        int maxVacantSpanXSpanY;
        int maxVacantSpanY;
        int maxVacantSpanYSpanX;
        int screen;
        int spanX;
        int spanY;
        boolean valid;
        final ArrayList<VacantCell> vacantCells = new ArrayList<>(100);
        final Rect current = new Rect();

        CellInfo() {
        }

        static final class VacantCell {
            private static final int POOL_LIMIT = 100;
            private static VacantCell sRoot;
            int cellX;
            int cellY;
            private VacantCell next;
            int spanX;
            int spanY;
            private static final Object sLock = new Object();
            private static int sAcquiredCount = 0;

            VacantCell() {
            }

            static VacantCell acquire() {
                synchronized (sLock) {
                    if (sRoot == null) {
                        return new VacantCell();
                    }
                    VacantCell info = sRoot;
                    sRoot = info.next;
                    sAcquiredCount--;
                    return info;
                }
            }

            void release() {
                synchronized (sLock) {
                    if (sAcquiredCount < POOL_LIMIT) {
                        sAcquiredCount++;
                        this.next = sRoot;
                        sRoot = this;
                    }
                }
            }

            public String toString() {
                return "VacantCell[x=" + this.cellX + ", y=" + this.cellY + ", spanX=" + this.spanX + ", spanY=" + this.spanY + "]";
            }
        }

        void clearVacantCells() {
            ArrayList<VacantCell> list = this.vacantCells;
            int count = list.size();
            for (int i = 0; i < count; i++) {
                list.get(i).release();
            }
            list.clear();
        }

        void findVacantCellsFromOccupied(boolean[] occupied, int xCount, int yCount) {
            if (this.cellX < 0 || this.cellY < 0) {
                this.maxVacantSpanXSpanY = Integer.MIN_VALUE;
                this.maxVacantSpanX = Integer.MIN_VALUE;
                this.maxVacantSpanYSpanX = Integer.MIN_VALUE;
                this.maxVacantSpanY = Integer.MIN_VALUE;
                clearVacantCells();
                return;
            }
            boolean[][] unflattened = new boolean[xCount][yCount];
            for (int y = 0; y < yCount; y++) {
                for (int x = 0; x < xCount; x++) {
                    unflattened[x][y] = occupied[(y * xCount) + x];
                }
            }
            CellLayout.findIntersectingVacantCells(this, this.cellX, this.cellY, xCount, yCount, unflattened);
        }

        boolean findCellForSpan(int[] cellXY, int spanX, int spanY) {
            return findCellForSpan(cellXY, spanX, spanY, true);
        }

        boolean findCellForSpan(int[] cellXY, int spanX, int spanY, boolean clear) {
            ArrayList<VacantCell> list = this.vacantCells;
            int count = list.size();
            boolean found = false;
            if (this.spanX >= spanX && this.spanY >= spanY) {
                cellXY[0] = this.cellX;
                cellXY[1] = this.cellY;
                found = true;
            }
            for (int i = 0; i < count; i++) {
                VacantCell cell = list.get(i);
                if (cell.spanX == spanX && cell.spanY == spanY) {
                    cellXY[0] = cell.cellX;
                    cellXY[1] = cell.cellY;
                    found = true;
                    break;
                }
            }
            for (int i2 = 0; i2 < count; i2++) {
                VacantCell cell2 = list.get(i2);
                if (cell2.spanX >= spanX && cell2.spanY >= spanY) {
                    cellXY[0] = cell2.cellX;
                    cellXY[1] = cell2.cellY;
                    found = true;
                    break;
                }
            }
            if (clear) {
                clearVacantCells();
            }
            return found;
        }

        public String toString() {
            return "Cell[view=" + (this.cell == null ? "null" : this.cell.getClass()) + ", x=" + this.cellX + ", y=" + this.cellY + "]";
        }
    }

    public boolean lastDownOnOccupiedCell() {
        return this.mLastDownOnOccupiedCell;
    }
}
