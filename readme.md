# Android记事本应用实验报告

## 1. 项目简介

本项目是一个基于Android平台开发的记事本应用，旨在提供简洁、高效的笔记管理功能。应用采用了现代化的Android开发技术栈，包括Java语言、SQLite数据库、RecyclerView组件等，实现了笔记的创建、查看、编辑、删除、搜索、分类和分享等功能。

## 2. 功能概述

### 2.1 基本功能

#### 2.1.1 展示所有笔记
- 以列表形式展示所有笔记，每条笔记包含标题、内容预览、时间戳和标签
- 支持按时间顺序排列，最新笔记显示在顶部
- 标签以独立样式显示，区分不同类型的笔记

![展示所有笔记](运行结果截图/初始应用功能1.1_展示所有笔记(附时间戳，分类).png)

#### 2.1.2 搜索功能
- 支持通过关键词搜索笔记标题和内容
- 实时显示搜索结果，无需额外点击搜索按钮

![查询功能](运行结果截图/初始应用功能2.1_查询.png)

#### 2.1.3 添加笔记
- 提供简洁的笔记编辑界面
- 支持输入标题、内容和选择标签
- 自动记录笔记创建时间

![添加笔记1](运行结果截图/初始应用功能3.1_添加笔记.png)
![添加笔记2](运行结果截图/初始应用功能3.2_添加笔记.png)
![添加笔记3](运行结果截图/初始应用功能3.3_添加笔记.png)

#### 2.1.4 删除笔记
- 支持通过长按或滑动等方式删除笔记
- 删除操作安全可靠，避免误删

![删除笔记](运行结果截图/初始应用功能4.1_删除笔记.png)

#### 2.1.5 修改笔记
- 支持编辑已存在的笔记内容
- 保留原有笔记的基本信息，仅更新修改部分

![修改笔记](运行结果截图/初始应用功能5.1_修改笔记.png)

### 2.2 拓展功能

#### 2.2.1 笔记分类
- 提供标签选择功能，包括"工作"、"生活"、"学习"、"其他"、"无"
- 支持按标签筛选和查看特定类型的笔记
- 标签以独立样式显示，提升视觉效果

![笔记分类](运行结果截图/拓展应用功能1.1_笔记分类.png)

#### 2.2.2 分享笔记
- 支持将笔记内容分享到其他应用
- 分享内容包含笔记标题和完整内容
- 兼容多种分享渠道和应用

![分享笔记1](运行结果截图/拓展应用功能2.1_分享笔记.png)
![分享笔记2](运行结果截图/拓展应用功能2.2_分享笔记.png)
![分享笔记3](运行结果截图/拓展应用功能2.3_分享笔记.png)
![分享笔记4](运行结果截图/拓展应用功能2.4_分享笔记.png)

## 3. 技术实现详解

### 3.1 数据存储
- 使用SQLite数据库存储笔记数据，包括标题、内容、创建时间、修改时间和标签
- 实现了完整的数据库CRUD操作，通过NoteDbHelper类管理数据库连接
- 使用ContentValues封装数据，提高数据操作的安全性和效率

### 3.2 界面设计
- 采用Material Design设计风格，提供简洁、直观的用户界面
- 使用RecyclerView组件展示笔记列表，支持高效滚动和数据更新
- 实现了响应式布局，适配不同屏幕尺寸的Android设备

### 3.3 核心组件
- **NoteAdapter**: 负责将笔记数据绑定到RecyclerView的列表项中，实现数据与视图的分离
- **NoteDbHelper**: 管理数据库连接和版本控制，确保数据的一致性和可靠性
- **MainActivity**: 应用的主界面，处理用户交互和笔记列表的展示
- **NoteEditActivity**: 笔记编辑界面，负责笔记的创建和修改功能

### 3.4 标签功能实现
- 将标签功能从输入式改为选择式，提供固定的标签选项
- 使用Spinner组件实现标签选择，默认选择"无"
- 标签为"无"时不显示标签，其他标签以独立样式显示在时间戳下方
- 使用自定义Drawable实现标签的圆角矩形背景，提升视觉效果

## 4. 核心代码

### 4.1 数据库操作
```java
// 创建数据库表
@Override
public void onCreate(SQLiteDatabase db) {
    String CREATE_NOTES_TABLE = "CREATE TABLE " + NoteContract.NoteEntry.TABLE_NAME + " (" +
            NoteContract.NoteEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            NoteContract.NoteEntry.COLUMN_TITLE + " TEXT NOT NULL, " +
            NoteContract.NoteEntry.COLUMN_CONTENT + " TEXT, " +
            NoteContract.NoteEntry.COLUMN_TIMESTAMP + " INTEGER NOT NULL, " +
            NoteContract.NoteEntry.COLUMN_TAG + " TEXT);";
    db.execSQL(CREATE_NOTES_TABLE);
}

// 插入笔记
public long insertNote(String title, String content, String tag) {
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(NoteContract.NoteEntry.COLUMN_TITLE, title);
    values.put(NoteContract.NoteEntry.COLUMN_CONTENT, content);
    values.put(NoteContract.NoteEntry.COLUMN_TAG, tag);
    values.put(NoteContract.NoteEntry.COLUMN_TIMESTAMP, System.currentTimeMillis());
    long id = db.insert(NoteContract.NoteEntry.TABLE_NAME, null, values);
    db.close();
    return id;
}
```

### 4.2 笔记列表展示
```java
// 绑定笔记数据到视图
@Override
public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
    Note note = notesList.get(position);
    holder.noteTitleTextView.setText(note.getTitle());
    holder.noteContentTextView.setText(note.getContent());
    holder.noteTimestampTextView.setText(formatTimestamp(note.getTimestamp()));
    
    // 设置标签显示
    if (note.getTag() != null && !note.getTag().isEmpty()) {
        holder.noteTagTextView.setText(note.getTag());
        holder.noteTagTextView.setVisibility(View.VISIBLE);
    } else {
        holder.noteTagTextView.setVisibility(View.GONE);
    }
}
```

### 4.3 标签选择功能
```java
// 设置标签选择监听
Spinner tagSpinner = findViewById(R.id.noteTagSpinner);
ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
        R.array.tag_options, android.R.layout.simple_spinner_item);
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
tagSpinner.setAdapter(adapter);

// 获取选中的标签
String selectedTag = tagSpinner.getSelectedItem().toString();
// 如果选择"无"，则将标签设为null
if (selectedTag.equals("无")) {
    selectedTag = null;
}
```

## 5. 总结

本项目成功实现了一个功能完整、界面友好的Android记事本应用。通过本次实验，我们掌握了Android应用开发的基本流程和核心技术，包括：

1. SQLite数据库的使用，实现了数据的持久化存储
2. RecyclerView组件的应用，实现了高效的列表展示
3. 自定义视图和样式的开发，提升了应用的视觉效果
4. 标签功能的设计和实现，提高了笔记管理的效率
5. 分享功能的集成，增强了应用的实用性

应用在功能上满足了用户的基本需求，包括笔记的创建、查看、编辑、删除、搜索、分类和分享等。在界面设计上，采用了简洁、直观的风格，提供了良好的用户体验。

未来可以进一步拓展的功能包括：
1. 笔记的备份和恢复功能
2. 笔记的加密保护
3. 云同步功能
4. 更多的标签管理选项
5. 笔记的富文本编辑功能

通过本次实验，我们不仅学习了Android应用开发的技术知识，还培养了软件设计和开发的能力，为今后的移动应用开发打下了坚实的基础。