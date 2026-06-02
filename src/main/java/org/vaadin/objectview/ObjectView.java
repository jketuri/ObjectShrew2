/**
 * Copyright 2011-2019 Joonas Keturi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.vaadin.objectview;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.TimeZone;
import java.util.function.BiFunction;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletInputStream;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import javax.wsdl.WSDLException;
import javax.xml.stream.XMLStreamException;
import javax.xml.transform.TransformerException;

import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.FocusNotifier.FocusEvent;
import com.vaadin.flow.component.PropertyDescriptor;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.Column;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.page.Page;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.tabs.Tabs.SelectedChangeEvent;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ErrorLevel;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.binder.Validator;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.converter.Converter;
import com.vaadin.flow.data.renderer.Renderer;
import com.vaadin.flow.data.selection.SingleSelectionEvent;
import com.vaadin.flow.dom.ElementFactory;
import com.vaadin.flow.function.DeploymentConfiguration;
import com.vaadin.flow.function.ValueProvider;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.InputStreamFactory;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServlet;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.shared.ApplicationConstants;
import com.vaadin.flow.theme.AbstractTheme;
import com.vaadin.flow.theme.lumo.Lumo;
import com.vaadin.flow.theme.material.Material;

import org.apache.axis2.AxisFault;

import org.apache.bcel.classfile.ClassFormatException;
import org.apache.bcel.classfile.Constant;
import org.apache.bcel.classfile.ConstantClass;
import org.apache.bcel.classfile.ConstantPool;
import org.apache.bcel.classfile.ConstantUtf8;
import org.apache.bcel.classfile.JavaClass;
import org.apache.bcel.classfile.Utility;
import org.apache.bcel.util.ClassLoaderRepository;
import org.apache.bcel.util.Repository;

import org.vaadin.common.Support;

import org.xml.sax.SAXException;

/**
 * <pre>
 * User interface
 *
 * <i>type</i> get<i>FieldName</i>()
 * void set<i>FieldName</i>(<i>type</i> <i>FieldName</i>)
 * void edit<i>FieldName</i>(<i>type</i> <i>FieldName</i>)
 * void validate<i>FieldName</i>(Object <i>FieldName</i>)
 * boolean disabled<i>FieldName</i>()
 * boolean invisible<i>FieldName</i>()

 * If <i>FieldName</i> is prefixed with word Form, field is not used in tables.
 * If <i>FieldName</i> is prefixed with word Optional, field is not required.
 * If <i>FieldName</i> starts with words Text, Title or MainTitle,
 * field is not input field, but returns translatable text.
 * If <i>FieldName</i> starts with word Group and is a collection type
 * or has value list, it is shown as separate selections.
 * If <i>FieldName</i> ends with word Password and is a string,
 * it is shown as password field with covered characters.
 * If <i>FieldName</i> ends with word ApplicationWindow and is an object,
 * it is a native browser window.
 * If <i>FieldName</i> ends only with word Window and is an object,
 * it is a subwindow inside main window.
 * Windows can be opened giving their path name
 * in list of component names to be updated in other methods.
 * If <i>FieldName</i> is prefixed with word Volatile, it is not
 * stored in database if persistence is used.
 * If <i>FieldName</i> is prefixed with word Storage or Model, it is only
 * stored in database when persisted or used only in web services
 * and not shown in user interface.
 * Prefix words must appear in order storage, link, form, optional, volatile.
 * If field has no set method, it is read only field.
 * If type is a collection, it must be in return type of get-method a separate class
 * extended from collection type and having element class
 * as type parameter. In set- and edit-methods this type must be a plain collection
 * type with type parameter. For example:
 *
 * public static class SomeSet extends HashSet&lt;String&gt; {
 * }
 *
 * SomeSet getSomeSet()
 * void setSomeSet(Set&lt;String&gt; someSet)
 * void editSomeSet(Set&lt;String&gt; someSet)
 *
 * type :=
 * boolean                    : check box
 * extends java.util.Calendar : calendar with date and time
 * extends java.util.Date     : calendar with date and time
 * java.sql.Date              : calendar with date without time
 * char                       : string with length of one
 * byte, short, integer, long : integer text field
 * float, double              : floating point text field
 * java.math.BigDecimal       : decimal number text field
 * java.math.BigInteger       : integer text field
 * enumeration                : selection box or group with values of enumeration
 * String                     : text field
 * List, array                : table
 * Set                        : multiple selection box or group
 *
 * Methods without get- or set-verbs, represent actions, and are shown as buttons
 * in the user interface. For example
 *
 * public String[] action() {...
 *
 * Action methods return array of strings. First string can be path name of component
 * to navigate after action. Path name of component is a dot separated list of
 * simple class names (without package names) and field names with small first letter
 * from first component to target component.
 * Other strings may be path names of components which should be updated after action.
 * First string can also be null, and no navigation will occur. Return value
 * of method can be null also, and no navigation will occur, and no fields will
 * be updated.
 * If field is a table, and the field name starts with word Form, it is
 * sequence of forms.
 * If the field name starts with word Link, it is a sequence of links.
 * If the field name starts with word Tab, it is a sequence of tabs in tab sheet.
 * Otherwise it is a table of element type whose class is given
 * in the type parameter or in the array member type.
 * Every class which represents a tab, may contain method 'start':
 *
 * public String[] start()
 *
 * When user navigates to this tab or when the tab is created, this method is
 * always called. It can return array of strings containing path names of components
 * which should be updated in user interface. It can return also null, if update is
 * not needed. This method is not mandatory.
 *
 * <i>type</i>[] values<i>FieldName</i>()
 * values of selection box or group without enumeration type
 *
 * <i>type</i> getLink<i>FieldName</i>()
 *   link type with methods:
 * String navigate()
 *   returns path name of component to navigate.
 * String getSource()
 *   returns URL to navigate
 * String getTarget()
 *   returns window target name where to open source URL
 * String getName()
 *   returns name of link which can be translated
 *
 * <i>MenuList</i> get<i>FieldName</i>Menu()
 *   menu with methods:
 * String getName()
 *   returns name of menu item which can be translated
 * String getIcon()
 *   returns URL for menu item icon if it contains colon, otherwise path from class loader.
 *   This method is optional or it can return null
 * <i>MenuList</i> getMenu()
 *   returns menu item list. This is menu list below menu bar, or sub menu item list
 *   This method is optional or it can return null
 * String[] execute()
 *   executes menu item action. Return list operates as in action methods.
 *
 * String icon<i>FieldName</i>()
 *   returns URL for button icon if it contains colon, otherwise path from class loader
 *
 * If getter-method returns object, which is in package com.vaadin or org.vaadin,
 * it must inherit class com.vaadin.ui.Component, and it is added
 * to user interface as such.
 * With this feature it is possible for example to add Embedded-components like images to user interface,
 * and any custom component, like some add-on component.
 * 
 * boolean disabled()
 *  If form object is disabled.
 * boolean invisible()
 *  If form object is invisible.
 * ObjectView.LayoutType layoutType()
 *  Layout type of form object.
 *
 * Methods with field name locale handles locale changes.
 * public void setLocale(final String locale) {
 * public String getLocale() {
 * public String[] editLocale(final String locale) {
 * public String[] valuesLocale() {
 * Locale values must be of format language_country_variant (two last elements optional)
 *
 * If object has method of signature:
 * public void themes(final String[] themeValues) {
 * This method receives available theme names.
 *
 * Methods with field name theme handles theme changes.
 * public void setTheme(final String theme) {
 * public String getTheme() {
 * public String[] editTheme(final String theme) {
 * public String[] valuesTheme() {
 *
 * Persistence
 *
 * These methods must be defined in main class if persistence is required:
 *
 * import org.vaadin.objectview.ObjectView.StorageType;
 *
 * public StorageType storageType() {
 *      return StorageType.TDB; // gives type of storage, resource description framework database
 * }
 *
 * public String storageDirectory() {
 *     return new File(System.getProperty("user.home"), "storage").getPath(); // gives directory of database files
 * }
 *
 * These methods can be defined in any user interface class for persistence:
 *
 * public String id()
 * public <i>StorageObjectType</i> getStartSearch()
 * public void setStartSearch(final <i>StorageObjectType</i> <i>name</i>)
 * public <i>StorageObjectType</i> get<i>FieldName</i>StoreSearch()
 * public void set<i>FieldName</i>StoreSearch(<i>StorageObjectType</i>)
 * public <i>StorageObjectType</i> get<i>FieldName</i>Store()
 * public String[] <i>FieldName</i>Store()
 * public <i>StorageObjectType</i> get<i>FieldName</i>Search()
 * public void set<i>FieldName</i>Search(final <i>StorageObjectType</i> <i>FieldName</i>)
 * public String[] <i>FieldName</i>Search()
 * public <i>StorageObjectType</i> get<i>FieldName</i>Remove()
 * public String[] <i>FieldName</i>Remove()
 *
 * id-method can return resource identifier for object. If this method is missing
 * identifier is same as class name, and there will be only one instance in database.
 * <i>StorageObjectType</i> must be a class defined separately and implementing
 * java.util.List and having element class as type parameter, or it must be
 * a class having getter- and setter-methods for different types of element lists.
.* For example:
 * 
 * public static class StorageList extends ArrayList&lt;<i>ObjectType</i>&gt; {
 * }
 *
 * public static class StorageObjectType {
 *
 * StorageList getStorageList()
 * void setStorageList(StorageList storageList)
 *
 * }
 *
 * Accessor-methods marked with Search-word must be return object of this type which is
 * used as search parameters for database. Every object in list is used separately
 * as search parameters making conjunction of all non-null fields. Result of
 * these searches are added to list of the same type. Different object types can be searched
 * when search-method returns object containing different list types.
 * Search-method with Start-word is called when user interface object is first
 * created, and afterwards every time when user interface object is selected as one
 * tab in tab sheet.
 * Other search-methods are called when button is pressed connected to method whose name starts with
 * same field name as in search-method, like:
 *
 * public String[] <i>FieldName</i>Search()
 *
 * Also they are called when field with same name as in search-method is changed. For example:
 *
 * public SomeList get<i>FieldName</i>()
 *
 * Results of search-methods are returned to calling object with corresponding set-method.
 * When button method has corresponding get-method marked with Store-word, it is called
 * to get fields to be stored in database.
 * When button method has corresponding get-method marked with Remove-word, it is called
 * to get fields to be removed from database.
 *
 * Web services
 *
 * This method must be defined in main class if web services are required:
 *
 * public String namespace() {
 *      return "http://dummy.org"; // gives namespace for web services
 * }
 *
 * These methods can be defined in any user interface class for web services:
 *
 * public <i>WebRequestObjectType</i> get<i>FieldName</i>Request()
 * public void set<i>FieldName</i>Request(final <i>WebRequestObjectType</i> <i>FieldName</i>)
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>Response()
 * public void set<i>FieldName</i>Response(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>RetrieveSearch()
 * public void set<i>FieldName</i>RetrieveSearch(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public void <i>FieldName</i>Retrieve()
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>UpdateSearch()
 * public void set<i>FieldName</i>UpdateSearch(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public void <i>FieldName</i>Update()
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>AddSearch()
 * public void set<i>FieldName</i>AddSearch(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public void <i>FieldName</i>Add()
 * public void <i>FieldName</i>Delete()
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>ClientRetrieveSearch()
 * public void set<i>FieldName</i>ClientRetrieveSearch(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public void <i>FieldName</i>ClientRetrieve()
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>ClientUpdateSearch()
 * public void set<i>FieldName</i>ClientUpdateSearch(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public void <i>FieldName</i>]ClientUpdate()
 * public <i>WebRequestObjectListType</i> get<i>FieldName</i>ClientAddSearch()
 * public void set<i>FieldName</i>ClientAddSearch(final <i>WebRequestObjectListType</i> <i>FieldName</i>)
 * public void <i>FieldName</i>ClientAdd()
 * public void <i>FieldName</i>ClientDelete()
 * public String client<i>FieldName</i>Action()
 * public String client<i>FieldName</i>LocationURI()
 * public String client<i>FieldName</i>Username()
 * public String client<i>FieldName</i>Password()
 * public String client<i>FieldName</i>MessageType()
 * public String client<i>FieldName</i>RequestType()
 * public boolean client<i>FieldName</i>Plain()
 *
 * All methods starting with word 'client' are reserved.
 *
 * Storage- and web client operations are triggered by button clicks,
 * and they can be also called by the following method from class ObjectView:
 *
 * public String[] callExecutor(final String namePath)
 *
 * Name path to executor method of button is given in namePath.
 *
 * </pre>
 */
public abstract class ObjectView extends UI {
    private final static long serialVersionUID = 0L;

    public static enum LayoutType {
        APP_LAYOUT(AppLayout.class),
            FLEX_LAYOUT(FlexLayout.class),
            FORM_LAYOUT(FormLayout.class),
            HORIZONTAL_LAYOUT(HorizontalLayout.class),
            SPLIT_LAYOUT(SplitLayout.class),
            VERTICAL_LAYOUT(VerticalLayout.class);

        private final Class<? extends Component> type;

        LayoutType(final Class<? extends Component> type) {
            this.type = type;
        }
        
        public Class<? extends Component> getType() {
            return type;
        }

    };

    abstract static class ObjectViewConverter<MODEL>
        implements Converter<String, MODEL> {

        public abstract Result<MODEL> convertToModel(final String value,
                                                     final ValueContext context);

        public String convertToPresentation(final MODEL value,
                                            final ValueContext context) {;
            return value != null ? String.valueOf(value) : "";
        }

    }

    static class ObjectViewDateConverter
        implements Converter<Date, Date> {
        private final static long serialVersionUID = 0L;

        public Result<Date> convertToModel(final Date value,
                                           final ValueContext context) {
            if (value == null) {
                return Result.ok(value);
            }
            long time = value.getTime();
            time -= time % 1000;
            return Result.ok(new Date(time));
        }

        public Date convertToPresentation(final Date value,
                                          final ValueContext context) {
            return value;
        }

    }

    public static enum StorageType {TDB, TDB2, RDF4J};

    static Converter<String, Character> characterConverter
        = new ObjectView.ObjectViewConverter<Character>() {
        private final static long serialVersionUID = 0L;

        public Result<Character> convertToModel(final String value,
                                                final ValueContext context) {
            if (value.length() > 1) {
                return Result.error("");
            }
            return Result.ok("".equals(value) ? null : value.charAt(0));
        }

    };
    static Converter<String, Byte> byteConverter
        = new ObjectView.ObjectViewConverter<Byte>() {
        private final static long serialVersionUID = 0L;

        public Result<Byte> convertToModel(final String value,
                                           final ValueContext context) {
            return Result.ok("".equals(value) ? null : Byte.valueOf(value));
        }

    };
    static Converter<String, Short> shortConverter
        = new ObjectView.ObjectViewConverter<Short>() {
        private final static long serialVersionUID = 0L;

        public Result<Short> convertToModel(final String value,
                                            final ValueContext context) {
            return Result.ok("".equals(value) ? null : Short.valueOf(value));
        }

    };
    static Converter<String, Integer> integerConverter
        = new ObjectView.ObjectViewConverter<Integer>() {
        private final static long serialVersionUID = 0L;

        public Result<Integer> convertToModel(final String value,
                                              final ValueContext context) {
            return Result.ok("".equals(value) ? null : Integer.valueOf(value));
        }

    };
    static Converter<String, Long> longConverter
        = new ObjectView.ObjectViewConverter<Long>() {
        private final static long serialVersionUID = 0L;

        public Result<Long> convertToModel(final String value,
                                           final ValueContext context) {
            return Result.ok("".equals(value) ? null : Long.valueOf(value));
        }

    };
    static Converter<String, Float> floatConverter
        = new ObjectView.ObjectViewConverter<Float>() {
        private final static long serialVersionUID = 0L;

        public Result<Float> convertToModel(final String value,
                                            final ValueContext context) {
            return Result.ok("".equals(value) ? null : Float.valueOf(value));
        }

    };
    static Converter<String, Double> doubleConverter
        = new ObjectView.ObjectViewConverter<Double>() {
        private final static long serialVersionUID = 0L;

        public Result<Double> convertToModel(final String value,
                                             final ValueContext context) {
            return Result.ok("".equals(value) ? null : Double.valueOf(value));
        }

    };
    static Converter<String, BigDecimal> bigDecimalConverter
        = new ObjectView.ObjectViewConverter<BigDecimal>() {
        private final static long serialVersionUID = 0L;

        public Result<BigDecimal> convertToModel(final String value,
                                                 final ValueContext context) {
            return Result.ok("".equals(value) ? null : new BigDecimal(value));
        }

    };
    static Converter<String, BigInteger> bigIntegerConverter
        = new ObjectView.ObjectViewConverter<BigInteger>() {
        private final static long serialVersionUID = 0L;

        public Result<BigInteger> convertToModel(final String value,
                                                 final ValueContext context) {
            return Result.ok("".equals(value) ? null : new BigInteger(value));
        }

    };
    static Converter<Date, Date> dateConverter = new ObjectView.ObjectViewDateConverter();
    static Converter<String, Object> defaultConverter
        = new ObjectView.ObjectViewConverter<Object>() {
        private final static long serialVersionUID = 0L;

        public Result<Object> convertToModel(final String value,
                                             final ValueContext context) {
            return Result.ok(null);
        }

    };

    protected final Map<String, ObjectView.FieldInfo> typeFieldInfoMap
        = new HashMap<String, ObjectView.FieldInfo>();
    protected final Map<String, ObjectView.FieldInfo> executorFieldInfoMap
        = new HashMap<String, ObjectView.FieldInfo>();
    protected final Map<String, Component> componentMap = new HashMap<String, Component>();
    protected final Map<String, Component> selectMap = new HashMap<String, Component>();
    protected final Map<String, Tabs> tabsMap = new HashMap<String, Tabs>();
    protected final Map<String, ContextMenu> menuMap = new HashMap<String, ContextMenu>();

    protected Map<String, Object> defaultValues = null;
    protected Set<String> disabledSet = null;
    protected Set<String> invisibleSet = null;
    protected Locale locale = null;
    protected Locale defaultLocale = null;
    protected ResourceBundle resourceBundle = null;
    protected String bundleName = null;
    protected ObjectViewWebService webService = null;
    protected ObjectViewWebClient webClient = null;
    protected ObjectViewStorage<Object> storage = null;

    public static class FieldInfo {
        public Class<?> elementType = null;
        public Class<Enum> enumType  = null;
        public Class<?> type = null;
        public Method accessor = null;
        public Method mutator = null;
        public Method executor = null;
        public Method editor = null;
        public Method validator = null;
        public Method disabled = null;
        public Method invisible = null;
        public String name = null;
        public String namePath = null;
        public String namespace = null;
        public boolean hasDefault = false;
        public boolean isArray = false;
        public boolean isList = false;
        public boolean isSimple = false;
        public boolean isEditable = false;
        public boolean isForm = false;
        public boolean isLink = false;
        public boolean isMenu = false;
        public boolean isCustom = false;
        public boolean isOptional = false;
        public boolean isReadOnly = false;
        public boolean isVolatile = false;
        public boolean isLocale = false;
        public boolean isTheme = false;
        public boolean isRequest = false;
        public boolean isResponse = false;
        public boolean isProtected = false;
        public boolean isError = false;
        public boolean isClient = false;
        public boolean isAttribute = false;
        public int minLength = 0;
        public int maxLength = 0;
        public String pattern = null;
        public List<String> values = null;
        public ObjectView.FieldInfo executorFieldInfo = null;
        public ObjectView.FieldInfo requestFieldInfo = null;
        public ObjectView.FieldInfo responseFieldInfo = null;
        public ObjectView.FieldInfo clientFieldInfo = null;
        public List<ObjectView.FieldInfo> fieldInfoList = null;
        public Map<String, ObjectView.FieldInfo> fieldInfoMap = null;
        public Map<String, ObjectView.FieldInfo> formFieldInfoMap = null;
        public Object property = null;
        public Object valueObject = null;
        public Object object = null;

        public String toString() {
            return Support.toString(this);
        }

    }

    public static class TableData implements Serializable {
        private final static long serialVersionUID = 0L;

        protected Map<String, ObjectView.FieldInfo> fieldInfoMap = null;
        protected Grid table = null;
        protected List<Object> dataList = null;
        protected Map<Object, Object> dataMap = null;
        protected Class elementType = null;
        protected String namePath = null;
        protected boolean isSingle = false;
        protected boolean isFormTable = false;

        public String toString() {
            return Support.toString(this);
        }

    }

    public class ObjectViewWindowUI extends UI {
        private final static long serialVersionUID = 0L;

        @Override
        protected void init(VaadinRequest request) {
        }

    }

    class ObjectViewCommand implements ComponentEventListener<ClickEvent<MenuItem>> {
        private final static long serialVersionUID = 0L;

        Object item = null;

        ObjectViewCommand(final Object item) {
            this.item = item;
        }

        public void onComponentEvent(ClickEvent<MenuItem> event) {
            navigate(event.getSource(), "execute");
        }

    }

    class ObjectViewFormTableFieldFactory<T> implements BiFunction<Renderer<T>, String, FormLayout> {
        private final static long serialVersionUID = 0L;

        private final Repository repository;
        private final String name;
        private final String namePath;
        private final TableData tableData;
        private final FormClickListener formClickListener;
        private final boolean isReadOnly;

        ObjectViewFormTableFieldFactory(final Repository repository,
                                        final String name,
                                        final String namePath,
                                        final TableData tableData,
                                        final FormClickListener formClickListener,
                                        final boolean isReadOnly) {
            this.repository = repository;
            this.name = name;
            this.namePath = namePath;
            this.tableData = tableData;
            this.formClickListener = formClickListener;
            this.isReadOnly = isReadOnly;
        }

        public FormLayout apply(Renderer<T> renderer,
                                   String columnId) {
            Exception exception = null;
            try {
                return makeForm(repository, namePath + "." + tableData.elementType.getSimpleName(),
                                null, null, null, null, null, null, null, null, formClickListener,
                                false, false, isReadOnly, false, true);
            } catch (final ClassNotFoundException classNotFoundException) {
                exception = classNotFoundException;
            } catch (final IOException ioException) {
                exception = ioException;
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InstantiationException instantiationException) {
                exception = instantiationException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            } catch (final NoSuchMethodException noSuchMethodException) {
                exception = noSuchMethodException;
            } catch (final SAXException saxException) {
                exception = saxException;
            } catch (final TransformerException transformerException) {
                exception = transformerException;
            } catch (final URISyntaxException uriSyntaxException) {
                exception = uriSyntaxException;
            } catch (final WSDLException wsdlException) {
                exception = wsdlException;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
            return null;
        }

    }

    class ObjectViewTableFieldFactory<T> implements BiFunction<Renderer<T>, String, Grid.Column<T>> {
        private final static long serialVersionUID = 0L;

        private final Grid grid;
        private final Repository repository;
        private final String namePath;
        private final TableData tableData;
        private final FormClickListener formClickListener;
        private final boolean isSingle;

        ObjectViewTableFieldFactory(final Grid grid,
                                    final Repository repository,
                                    final String namePath,
                                    final TableData tableData,
                                    final FormClickListener formClickListener,
                                    final boolean isSingle) {
            this.grid = grid;
            this.repository = repository;
            this.namePath = namePath;
            this.tableData = tableData;
            this.formClickListener = formClickListener;
            this.isSingle = isSingle;
        }

        public Grid.Column<T> apply(Renderer<T> renderer,
                                    String columnId) {
            final ObjectView.FieldInfo fieldInfo = tableData.fieldInfoMap.get(columnId);
            Grid.Column column = new Grid.Column(grid, columnId, renderer);
            Exception exception = null;
            try {
                Component component = makeComponent(repository, null, columnId, null, fieldInfo.type, null,
                                                    formClickListener, fieldInfo, null, null,
                                                    false, false, isSingle, false, true);
                column.setEditorComponent(component);
                return column;
            } catch (final ClassNotFoundException classNotFoundException) {
                exception = classNotFoundException;
            } catch (final IOException ioException) {
                exception = ioException;
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InstantiationException instantiationException) {
                exception = instantiationException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            } catch (final NoSuchMethodException noSuchMethodException) {
                exception = noSuchMethodException;
            } catch (final SAXException saxException) {
                exception = saxException;
            } catch (final TransformerException transformerException) {
                exception = transformerException;
            } catch (final URISyntaxException uriSyntaxException) {
                exception = uriSyntaxException;
            } catch (final WSDLException wsdlException) {
                exception = wsdlException;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
            return null;
        }

    }

    class ObjectViewValidator implements Validator<String>  {
        private final static long serialVersionUID = 0L;

        private final Object object;
        private final String validatorName;

        ObjectViewValidator(final Object object,
                            final Method validator) {
            this.object = object;
            this.validatorName = validator.getName();
        }

        @Override
        public ValidationResult apply(String value,
                                      ValueContext context) {
            String errorMessage = null;
            final Method validator = ObjectView.getMethod(object.getClass(), validatorName);
            Exception exception = null;
            try {
                errorMessage = (String)validator.invoke(object, value);
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
            if (errorMessage != null) {
                return ValidationResult.create(getString(errorMessage), ErrorLevel.CRITICAL);
            }
            return ValidationResult.ok();
        }

    }

    class EditorListener implements ComponentEventListener<ComponentEvent<Component>> {
        private final static long serialVersionUID = 0L;

        private final Object object;
        private final String editorName;
        private final String searchName;
        private final boolean isLocale;
        private final boolean isTheme;
        private final Class type;
        private final Map<String, ObjectView.FieldInfo> fieldInfoMap;

        EditorListener(final Object object,
                       final Method editor,
                       final String searchName,
                       final boolean isLocale,
                       final boolean isTheme,
                       final Map<String, ObjectView.FieldInfo> fieldInfoMap) {
            this.object = object;
            this.editorName = editor.getName();
            this.searchName = searchName;
            this.isLocale = isLocale;
            this.isTheme = isTheme;
            this.type = editor.getParameterTypes().length > 0 ? editor.getParameterTypes()[0] : null;
            this.fieldInfoMap = fieldInfoMap;
        }

        public void searchData()
            throws IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException {
            if (fieldInfoMap != null) {
                storage.searchData(object, searchName, fieldInfoMap, 0, -1);
            }
        }

        public void onComponentEvent(ComponentEvent event) {
            final Component component = event.getSource();
            Exception exception = null;
            try {
                if (event instanceof FocusEvent) {
                    final Method editor = object.getClass().getMethod(editorName);
                    final String[] namePaths = (String[])editor.invoke(object);
                    if (namePaths != null) {
                        for (final String namePath : namePaths) {
                            updateComponent(namePath);
                        }
                    }
                    return;
                }
                if (!(event instanceof ComponentValueChangeEvent)) {
                    return;
                }
                final Object value = ((ComponentValueChangeEvent)event).getValue();
                final Method editor = object.getClass().getMethod(editorName, type);
                final String[] namePaths = (String[])editor.invoke(object, value);
                if (storage != null) {
                    searchData();
                }
                if (namePaths != null) {
                    for (final String namePath : namePaths) {
                        updateComponent(namePath);
                    }
                }
                if (isLocale) {
                    final StringTokenizer tokens = new StringTokenizer((String)value, "_");
                    String language = null, country = null, variant = null;
                    if (tokens.hasMoreTokens()) {
                        language = tokens.nextToken();
                        if (tokens.hasMoreTokens()) {
                            country = tokens.nextToken();
                            if (tokens.hasMoreTokens()) {
                                variant = tokens.nextToken();
                            }
                        }
                    }
                    Locale locale = null;
                    if (variant != null) {
                        locale = new Locale(language, country, variant);
                    } else if (country != null) {
                        locale = new Locale(language, country);
                    } else if (language != null) {
                        locale = new Locale(language);
                    }
                    if (locale != null) {
                        ObjectView.this.locale = locale;
                        setContextLocale(locale);
                    }
                }
                if (isTheme) {
                    UI.getCurrent().getElement().setAttribute("theme", (String)value);
                }
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InstantiationException instantiationException) {
                exception = instantiationException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            } catch (final NoSuchMethodException noSuchMethodException) {
                exception = noSuchMethodException;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
        }

    }

    class NavigatorListener implements ComponentEventListener<ClickEvent<Button>> {
        private final static long serialVersionUID = 0L;

        private final Object object;
        private final String navigatorName;

        NavigatorListener(final Object object,
                          final Method navigator) {
            this.object = object;
            this.navigatorName = navigator.getName();
        }

        public void onComponentEvent(ClickEvent<Button> event) {
            navigate(object, navigatorName);
        }

    }

    class StarterListener implements ComponentEventListener<SelectedChangeEvent> {
        private final static long serialVersionUID = 0L;

        public void onComponentEvent(Tabs.SelectedChangeEvent event) {
            final Tabs tabs = event.getSource();
            final Component tab = tabs.getSelectedTab();
            invokeStarter(tab);
        }

    }

    class FormClickListener implements ComponentEventListener<ClickEvent<Button>> {
        private final static long serialVersionUID = 0L;

        final List<TableData> tableDataList = new ArrayList<TableData>();
        final List<FormClickListener> subFormClickListeners = new ArrayList<>();
        final Map<Button, ObjectView.FieldInfo> executorFieldInfoMap = new HashMap<Button, ObjectView.FieldInfo>();
        final Map<String, ObjectView.FieldInfo> fieldInfoMap;
        final Object object;
        final FormLayout form;

        FormClickListener(final Map<String, ObjectView.FieldInfo> fieldInfoMap,
                          final Object object,
                          final FormLayout form) {
            this.fieldInfoMap = fieldInfoMap;
            this.object = object;
            this.form = form;
        }

        public void addSubFormClickListener(FormClickListener subFormClickListener) {
            subFormClickListeners.add(subFormClickListener);
        }

        public void getData()
            throws IllegalAccessException, InstantiationException, InvocationTargetException {
            for (final TableData tableData : tableDataList) {
                getTableData(tableData);
            }
            for (FormClickListener subFormClickListener : subFormClickListeners) {
                subFormClickListener.getData();
            }
        }

        public void putData()
            throws IllegalAccessException, InvocationTargetException {
            for (final TableData tableData : tableDataList) {
                putTableData(tableData);
            }
            for (FormClickListener subFormClickListener : subFormClickListeners) {
                subFormClickListener.putData();
            }
        }

        public void onComponentEvent(final ClickEvent<Button> clickEvent) {
            final Button button = clickEvent.getSource();
            Exception exception = null;
            try {
                getData();
                final ObjectView.FieldInfo fieldInfo = executorFieldInfoMap.get(button);
                final String[] namePaths = callExecutor(object, fieldInfo, fieldInfoMap);
                if (namePaths != null) {
                    final int length = namePaths.length;
                    if (length > 0) {
                        String namePath = namePaths[0];
                        if (namePath != null) {
                            final Component component = getComponent(namePath);
                            final Tabs tabs = (Tabs)getContainerComponent(namePath);
                            tabs.setSelectedTab((Tab)component);
                            invokeStarter(component);
                        }
                        for (int index = 1; index < length; index++) {
                            updateComponent(namePaths[index]);
                        }
                    }
                }
            } catch (final AxisFault axisFault) {
                exception = axisFault;
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InstantiationException instantiationException) {
                exception = instantiationException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            } catch (final MalformedURLException malformedURLException) {
                exception = malformedURLException;
            } catch (final NoSuchMethodException noSuchMethodException) {
                exception = noSuchMethodException;
            } catch (final URISyntaxException uriSyntaxException) {
                exception = uriSyntaxException;
            } catch (final XMLStreamException xmlStreamException) {
                exception = xmlStreamException;
            } catch (ObjectViewWebService.ConversionException conversionException) {
                exception = conversionException;
            }
            if (exception != null) {
                exception.printStackTrace();
                Notification.show("Error invoking service " + exception.toString());
            }
        }

    }

    class TableClickListener extends TableData
        implements ComponentEventListener<ClickEvent<Button>> {
        private final static long serialVersionUID = 0L;

        public Button removeButton = null;

        @Override
        public void onComponentEvent(ClickEvent<Button> clickEvent) {
            final Button button = clickEvent.getSource();
            if (button == removeButton) {
                final Set<Object> objects = table.getSelectedItems();
                dataList.removeAll(objects);
            } else {
                Exception exception = null;
                try {
                    if (isFormTable) {
                        final Object object = elementType.newInstance();
                        table.addItem(object);
                        dataList.add(object);
                    } else {
                        final Object itemId = table.addItem();
                        getTableItemData(this, itemId);
                    }
                } catch (final IllegalAccessException illegalAccessException) {
                    exception = illegalAccessException;
                } catch (final InstantiationException instantiationException) {
                    exception = instantiationException;
                } catch (final InvocationTargetException invocationTargetException) {
                    exception = invocationTargetException;
                }
                if (exception != null) {
                    throw new RuntimeException(exception);
                }
            }
            table.setPageLength(dataList.size());
        }

    }

    public static class RequestInfo {
        ObjectView objectView = null;
        HttpServletRequest request = null;
        HttpServletResponse response = null;
        Map<String, String[]> parameters = null;
    }

    protected static final ThreadLocal<ObjectView.RequestInfo> requestInfoThreadLocal
        = new ThreadLocal<ObjectView.RequestInfo>() {

        @Override
        protected ObjectView.RequestInfo initialValue() {
            return new ObjectView.RequestInfo();
        }

    };

    public abstract Object getObject();

    @Override
    protected void init(VaadinRequest request) {
        try {
            setup(getObject(), null, getServletContext());
        } catch (final ClassNotFoundException exception) {
            throw new RuntimeException(exception);
        } catch (final IOException exception) {
            throw new RuntimeException(exception);
        } catch (final IllegalAccessException exception) {
            throw new RuntimeException(exception);
        } catch (final InstantiationException exception) {
            throw new RuntimeException(exception);
        } catch (final InvocationTargetException exception) {
            throw new RuntimeException(exception);
        } catch (final NoSuchMethodException exception) {
            throw new RuntimeException(exception);
        } catch (final SAXException exception) {
            throw new RuntimeException(exception);
        } catch (final TransformerException exception) {
            throw new RuntimeException(exception);
        } catch (final URISyntaxException exception) {
            throw new RuntimeException(exception);
        } catch (final WSDLException exception) {
            throw new RuntimeException(exception);
        }
    }

    public void setContextLocale(final Locale locale)
        throws IllegalAccessException, InvocationTargetException {
        setLocale(locale);
        checkLocale();
        checkComponents();
    }

    public Object getContextObject() {
        final ServletContext servletContext = getServletContext();
        return servletContext.getAttribute(getClass().getName());
    }

    public void setContextObject(final Object object) {
        final ServletContext servletContext = getServletContext();
        servletContext.setAttribute(getClass().getName(), object);
    }

    public String[] getThemes() {
        final List<String> themeList = new ArrayList<String>();
        themeList.add("reindeer");
        themeList.add("runo");
        themeList.add("chameleon");
        themeList.add("base");
        final Set<String> resourcePaths = getServletContext().getResourcePaths("/VAADIN/themes/");
        if (resourcePaths != null) {
            Iterator<String> resourcePathItems = resourcePaths.iterator();
            while (resourcePathItems.hasNext()) {
                String name = resourcePathItems.next();
                themeList.add(name.endsWith("/") ? name.substring(0, name.length() - 1) : name);
            }
        }
        return themeList.toArray(new String[themeList.size()]);
    }

    public ServletContext getServletContext() {
        final VaadinServlet servlet = VaadinServlet.getCurrent();
        final ServletConfig config = servlet.getServletConfig();
        return config.getServletContext();
    }

    public ClassLoader getClassLoader() {
        return getServletContext().getClassLoader();
    }

    public Properties getProperties() {
        final VaadinService service = VaadinService.getCurrent();
        final DeploymentConfiguration configuration = service.getDeploymentConfiguration();
        return configuration.getInitParameters();
    }

    public static Method getMethod(final Class type,
                                   final String name) {
        try {
            return type.getMethod(name);
        } catch (final NoSuchMethodException noSuchMethodException) {}
        return null;
    }

    public static Method getMethod(final Method methods[],
                                   final String name) {
        for (final Method method : methods) {
            if (method.getName().equals(name)) {
                return method;
            }
        }
        return null;
    }

    public void setup(final Object object,
                      final Locale locale,
                      final ServletContext servletContext)
        throws ClassNotFoundException, IOException, IllegalAccessException, InstantiationException,
               InvocationTargetException, NoSuchMethodException, SAXException, TransformerException,
               URISyntaxException, WSDLException {
        if (Page.getCurrent() != null) {
            Page.getCurrent().setTitle(getClass().getSimpleName());
        }
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession != null) {
            vaadinSession.setConverterFactory(new DefaultConverterFactory() {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public <PRESENTATION, MODEL> Converter<PRESENTATION, MODEL> findConverter(Class<PRESENTATION> presentationType,
                                                                                              Class<MODEL> modelType) {
                        if (modelType.equals(String.class)) {
                            return null;
                        }
                        if (modelType.equals(Character.class)) {
                            return (Converter<PRESENTATION, MODEL>)ObjectView.characterConverter;
                        }
                        if (modelType.equals(Date.class)) {
                            return (Converter<PRESENTATION, MODEL>)ObjectView.dateConverter;
                        }
                        final Converter<PRESENTATION, MODEL> converter
                            = super.findConverter(presentationType, modelType);
                        if (converter != null) {
                            return converter;
                        }
                        final Package typePackage = modelType.getPackage();
                        if (!modelType.isArray()) {
                            if (typePackage == null) {
                                return null;
                            }
                            final String packageName = typePackage.getName();
                            if (packageName.startsWith("java.") || packageName.startsWith("javax.")
                                || packageName.startsWith("com.vaadin.") || packageName.startsWith("org.vaadin.")) {
                                return null;
                            }
                        }
                        return null;
                    }

                });
        }
        final Class objectClass = object.getClass();
        final Method storageTypeMethod = ObjectView.getMethod(objectClass, "storageType");
        defaultLocale = locale;
        if (storageTypeMethod != null) {
            final ObjectView.StorageType storageType = (ObjectView.StorageType)storageTypeMethod.invoke(object);
            if (storageType != null) {
                final Method storageDirectoryMethod = ObjectView.getMethod(objectClass, "storageDirectory");
                final String storageDirectory = (String)storageDirectoryMethod.invoke(object);
                storage = (ObjectViewStorage<Object>)Class.forName("org.vaadin.objectview.ObjectView" + (storageType == StorageType.TDB ? "TDB1" : storageType.toString()) + "Storage").getDeclaredConstructor(new Class[] {String.class}).newInstance(storageDirectory);
            }
        }
        final String name = objectClass.getSimpleName();
        bundleName = objectClass.getPackage().getName() + ".resources." + name;
        checkLocale();
        componentMap.put(name, this);
        final Method defaultValuesMethod = ObjectView.getMethod(objectClass, "defaultValues");
        if (defaultValuesMethod != null) {
            defaultValues = (Map<String, Object>)defaultValuesMethod.invoke(object);
        }
        final Method disabledSetMethod = ObjectView.getMethod(objectClass, "disabledSet");
        if (disabledSetMethod != null) {
            disabledSet = (Set<String>)disabledSetMethod.invoke(object);
        }
        final Method invisibleSetMethod = ObjectView.getMethod(objectClass, "invisibleSet");
        if (invisibleSetMethod != null) {
            invisibleSet = (Set<String>)invisibleSetMethod.invoke(object);
        }
        final Repository repository = new ClassLoaderRepository(getClass().getClassLoader());
        final List<ObjectView.FieldInfo> fieldInfoList = new ArrayList<ObjectView.FieldInfo>();
        final Map<String, ObjectView.FieldInfo> fieldInfoMap = new HashMap<String, ObjectView.FieldInfo>();
        final Form form
            = makeForm(repository, name, object, object.getClass(), null, null, fieldInfoList, fieldInfoMap, null,
                       getContent(), null, false, false, false, false, false);
        HorizontalLayout layout = new HorizontalLayout();
        layout.addComponent(form);
        layout.setSizeUndefined();
        setContent(layout);
        checkComponents();
        setTheme("reindeer");
        final Method namespaceMethod = ObjectView.getMethod(objectClass, "namespace");
        if (namespaceMethod != null) {
            final String namespace = (String)namespaceMethod.invoke(object);
            if (namespace != null) {
                webService = ObjectViewWebService.getObjectViewWebService(servletContext, object, namespace, name,
                                                                          fieldInfoList, typeFieldInfoMap);
                webClient = new ObjectViewWebClient(webService);
            }
        }
    }

    public void shutdown() {
        if (storage != null) {
            storage.close();
        }
    }

    public void checkNamespace(Object object,
                               final Class<?> objectType,
                               final String name,
                               final ObjectView.FieldInfo fieldInfo)
        throws IllegalAccessException, InstantiationException, InvocationTargetException {
        if (object == null) {
            object = objectType.newInstance();
        }
        final Method namespaceMethod = ObjectView.getMethod(object.getClass(), "namespace" + name);
        if (namespaceMethod != null) {
            fieldInfo.namespace = (String)namespaceMethod.invoke(object);
        }
    }

    public String[] callExecutor(final String namePath)
        throws AxisFault, IllegalAccessException, InstantiationException, InvocationTargetException,
               MalformedURLException, NoSuchMethodException, URISyntaxException, XMLStreamException,
               ObjectViewWebService.ConversionException {
        final ObjectView.FieldInfo fieldInfo = executorFieldInfoMap.get(namePath);
        return callExecutor(fieldInfo.object, fieldInfo, fieldInfo.fieldInfoMap);
    }

    protected String[] callExecutor(final Object object,
                                    final ObjectView.FieldInfo fieldInfo,
                                    final Map<String, ObjectView.FieldInfo> fieldInfoMap)
        throws AxisFault, IllegalAccessException, InstantiationException, InvocationTargetException,
               MalformedURLException, NoSuchMethodException, URISyntaxException, XMLStreamException,
               ObjectViewWebService.ConversionException {
        final Method executor = fieldInfo.executor;
        if (storage != null
            && ("store".equals(executor.getName()) || executor.getName().endsWith("Store")
                || "remove".equals(executor.getName()) || executor.getName().endsWith("Remove")
                || "add".equals(executor.getName()) || executor.getName().endsWith("Add") && !executor.getName().endsWith("ClientAdd")
                || "update".equals(executor.getName()) || executor.getName().endsWith("Update") && !executor.getName().endsWith("ClientUpdate")
                || "delete".equals(executor.getName()) || executor.getName().endsWith("Delete") && !executor.getName().endsWith("ClientDelete")
                )) {
            storage.searchData(object, executor.getName() + "Search", fieldInfoMap, 0, -1);
        }
        if (fieldInfo.isClient) {
            final ObjectView.FieldInfo clientFieldInfo = fieldInfo.clientFieldInfo != null
                ? fieldInfo.clientFieldInfo : fieldInfo;
            webClient.invokeService(clientFieldInfo.executorFieldInfo != null
                                    ? clientFieldInfo.executorFieldInfo : clientFieldInfo);
        }
        String[] namePaths = (String[])executor.invoke(object);
        if (fieldInfo.isClient && namePaths == null) {
            int dot = fieldInfo.namePath.lastIndexOf('.');
            if (dot != -1) {
                namePaths = new String[] {null, fieldInfo.namePath.substring(0, dot)};
            }
        }
        if (storage != null) {
            if ("store".equals(executor.getName()) || executor.getName().endsWith("Store")) {
                storage.storeData(object, executor.getName(), fieldInfoMap, false);
            } if ("add".equals(executor.getName()) || executor.getName().endsWith("Add") && !executor.getName().endsWith("ClientAdd")
                  || "update".equals(executor.getName()) || executor.getName().endsWith("Update") && !executor.getName().endsWith("ClientUpdate")) {
                storage.storeData(object, executor.getName() + "Store", fieldInfoMap, false);
            } else if ("search".equals(executor.getName()) || executor.getName().endsWith("Search")) {
                int begin = 0, end = -1;
                final ObjectView.FieldInfo beginFieldInfo = fieldInfoMap.get(executor.getName() + "Begin");
                if (beginFieldInfo != null) {
                    begin = (int)beginFieldInfo.accessor.invoke(object);
                }
                final ObjectView.FieldInfo endFieldInfo = fieldInfoMap.get(executor.getName() + "End");
                if (endFieldInfo != null) {
                    end = (int)endFieldInfo.accessor.invoke(object);
                }
                storage.searchData(object, executor.getName(), fieldInfoMap, begin, end);
            } else if ("retrieve".equals(executor.getName()) || executor.getName().endsWith("Retrieve") && !executor.getName().endsWith("ClientRetrieve")) {
                storage.searchData(object, executor.getName() + "Search", fieldInfoMap, 0, -1);
            } else if ("remove".equals(executor.getName()) || executor.getName().endsWith("Remove")) {
                storage.storeData(object, executor.getName(), fieldInfoMap, true);
            } else if ("delete".equals(executor.getName()) || executor.getName().endsWith("Delete") && !executor.getName().endsWith("ClientDelete")) {
                storage.storeData(object, executor.getName() + "Remove", fieldInfoMap, true);
            }
        }
        return namePaths;
    }

    protected void navigate(final Object object,
                            final String navigatorName) {
        final Method navigator = ObjectView.getMethod(object.getClass(), navigatorName);
        Exception exception = null;
        try {
            final String[] namePaths = (String[])navigator.invoke(object);
            for (int index = 1; index < namePaths.length; index++) {
                updateComponent(namePaths[index]);
            }
            final String namePath = namePaths[0];
            if (namePath != null) {
                Component component = getComponent(namePath);
                if (component instanceof Dialog) {
                    updateComponent(component, null);
                } else if (hasWord(namePath, "window", true, true)) {
                    updateComponent(component, namePath);
                } else {
                    final Tabs tabs = (Tabs)getContainerComponent(namePath);
                    tabs.setSelectedTab((Tab)component);
                }
                invokeStarter(component);
            }
        } catch (final IllegalAccessException illegalAccessException) {
            exception = illegalAccessException;
        } catch (final InstantiationException instantiationException) {
            exception = instantiationException;
        } catch (final InvocationTargetException invocationTargetException) {
            exception = invocationTargetException;
        } catch (final NoSuchMethodException noSuchMethodException) {
            exception = noSuchMethodException;
        }
        if (exception != null) {
            throw new RuntimeException(exception);
        }
    }

    protected SimpleDateFormat getDateFormat(Class type) {
        String pattern = null;
        if (java.sql.Date.class.equals(type)) {
            pattern = "yyyy-MM-dd";
        } else if (java.sql.Time.class.equals(type)) {
            pattern = "HH:mm:ss";
        } else {
            pattern = "yyyy-MM-dd HH:mm:ss";
        }
        return new SimpleDateFormat(pattern, locale);
    }

    protected Component getContainerComponent(final String namePath) {
        final int dot = namePath.lastIndexOf('.');
        return getComponent(dot != -1 ? namePath.substring(0, dot) : namePath);
    }

    protected Component getComponent(final String namePath) {
        final Component component = componentMap.get(namePath);
        if (component == null) {
            throw new RuntimeException("Component with name path '" + namePath + "' not found");
        }
        return component;
    }

    protected void checkLocale() {
        if (defaultLocale != null) {
            locale = defaultLocale;
        } else {
            final UI ui = UI.getCurrent();
            locale = ui.getLocale();
        }
        try {
            resourceBundle = ResourceBundle.getBundle(bundleName, locale);
        } catch (final MissingResourceException missingResourceException) {}
    }

    protected void checkMenuItems(final Iterator<MenuItem> menuItemIterator) {
        while (menuItemIterator.hasNext()) {
            final MenuItem menuItem = menuItemIterator.next();
            menuItem.setText(getString(menuItem.getDescription()));
            final List<MenuItem> children = menuItem.getChildren();
            if (children != null) {
                checkMenuItems(children.iterator());
            }
        }
    }

    protected void checkComponents()
        throws IllegalAccessException, InvocationTargetException {
        final Iterator<Tabs> tabsIterator = tabsMap.values().iterator();
        while (tabsIterator.hasNext()) {
            final Tabs tabs = tabsIterator.next();
            final Iterator<Component> componentIterator = tabs.getComponentIterator();
            while (componentIterator.hasNext()) {
                final Component component = (Component)componentIterator.next();
                final Object object = component.getData();
                final String name = object.getClass().getSimpleName();
                final Tab tab = tabs.getTab(component);
                tab.setCaption(getString(name));
            }
        }
        final Iterator<ContextMenu> menuIterator = menuMap.values().iterator();
        while (menuIterator.hasNext()) {
            final ContextMenu menu = menuIterator.next();
            checkMenuItems(menu.getItems().iterator());
        }
        final Iterator<Map.Entry<String, AbstractSelect>> selectEntryIterator = selectMap.entrySet().iterator();
        while (selectEntryIterator.hasNext()) {
            final Map.Entry<String, AbstractSelect> selectEntry = selectEntryIterator.next();
            String namePath = selectEntry.getKey();
            updateSelect(selectEntry.getValue(), namePath);
        }
        final Iterator<Component> componentIterator = componentMap.values().iterator();
        while (componentIterator.hasNext()) {
            final Component component = componentIterator.next();
            component.setLocale(locale);
            component.setCaption(component.getCaption());
        }
    }

    protected void getTableData(final TableData tableData)
        throws IllegalAccessException, InstantiationException, InvocationTargetException {
        if (!tableData.table.isEditable()) {
            return;
        }
        final Collection itemIds = tableData.table.getItemIds();
        for (final Object itemId : itemIds) {
            getTableItemData(tableData, itemId);
        }
    }

    protected void getTableItemData(final TableData tableData,
                                    final Object itemId)
        throws IllegalAccessException, InstantiationException, InvocationTargetException {
        final Collection containerPropertyIds = tableData.table.getContainerPropertyIds();
        final Item item = tableData.table.getItem(itemId);
        if (tableData.isSingle) {
            final Object propertyId = containerPropertyIds.iterator().next();
            final Object value = item.getItemProperty(propertyId).getValue(),
                oldValue = tableData.dataMap.get(itemId);
            if (oldValue != null) {
                int index = tableData.dataList.indexOf(oldValue);
                tableData.dataList.set(index, value);
            } else {
                tableData.dataList.add(value);
            }
            tableData.dataMap.put(itemId, value);
        } else {
            Object value = tableData.dataMap.get(itemId);
            if (value == null) {
                value = tableData.elementType.newInstance();
                tableData.dataList.add(value);
                tableData.dataMap.put(itemId, value);
                putTableItemData(tableData, itemId, value);
            } else {
                for (final Object aPropertyId : containerPropertyIds) {
                    final ObjectView.FieldInfo fieldInfo = tableData.fieldInfoMap.get((String)aPropertyId);
                    final Method mutator = fieldInfo.mutator;
                    if (mutator != null) {
                        Object propertyValue = item.getItemProperty(aPropertyId).getValue();
                        if ((fieldInfo.type.equals(Character.class) || fieldInfo.type.equals(Character.TYPE))
                            && propertyValue instanceof String) {
                            propertyValue = ((String)propertyValue).length() > 0 ? ((String)propertyValue).charAt(0) : null;
                        }
                        mutator.invoke(value, propertyValue);
                    }
                }
            }
        }
    }

    protected void putTableData(final TableData tableData)
        throws IllegalAccessException, InvocationTargetException {
        tableData.dataMap.clear();
        tableData.table.removeAllItems();
        for (final Object value : tableData.dataList) {
            if (tableData.isFormTable) {
                if (value != null) {
                    tableData.table.addItem(value);
                }
            } else {
                final Object itemId = tableData.table.addItem();
                putTableItemData(tableData, itemId, value);
                tableData.dataMap.put(itemId, value);
            }
        }
        tableData.table.setPageLength(tableData.dataList.size());
    }

    protected void putTableItemData(final TableData tableData,
                                    final Object itemId,
                                    Object value)
        throws IllegalAccessException, InvocationTargetException {
        final Collection containerPropertyIds = tableData.table.getContainerPropertyIds();
        final Item item = tableData.table.getItem(itemId);
        if (tableData.isSingle) {
            Object propertyId = containerPropertyIds.iterator().next();
            final Property property = item.getItemProperty(propertyId);
            if (value instanceof Character) {
                value = value.toString();
            }
            property.setValue(value);
        } else {
            for (final Object aPropertyId : containerPropertyIds) {
                final Method accessor = tableData.fieldInfoMap.get((String)aPropertyId).accessor;
                Object aValue = accessor.invoke(value);
                if (aValue != null) {
                    final Property property = item.getItemProperty(aPropertyId);
                    if (aValue instanceof Character) {
                        aValue = aValue.toString();
                    }
                    property.setValue(aValue);
                }
            }
        }
    }

    protected void updateComponent(String namePath)
        throws IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException {
        Component component = componentMap.get(namePath);
        if (component == null && namePath.endsWith(".values")) {
            namePath = namePath.substring(0, namePath.length() - ".values".length());
            component = getComponent(namePath);
            if (component != null) {
                updateSelect((AbstractSelect)component, namePath);
            }
        }
        if (component == null) {
            throw new RuntimeException("Component with name path '" + namePath + "' not found for update");
        }
        updateComponent(component, namePath);
    }

    protected void updateComponent(final Component component, final String namePath)
        throws IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException {
        if (storage != null) {
            final Collection<?> listeners = component.getListeners(Property.ValueChangeEvent.class);
            final Iterator<?> listenerItems = listeners.iterator();
            while (listenerItems.hasNext()) {
                final Object listener = listenerItems.next();
                if (listener instanceof ObjectView.EditorListener) {
                    ((ObjectView.EditorListener)listener).searchData();
                }
            }
        }
        if (namePath != null && hasWord(namePath, "window", true, true)) {
            if (component != this) {
                getPage().open(new ExternalResource(ApplicationConstants.APP_PROTOCOL_PREFIX + namePath), namePath, true);
            }
        } else if (component instanceof AbstractSelect) {
            final Property property = ((AbstractField)component).getPropertyDataSource();
            if (property != null) {
                boolean readOnly = ((AbstractField)component).isReadOnly();
                ((AbstractField)component).setReadOnly(false);
                final Object value = property.getValue();
                if (((AbstractSelect)component).isMultiSelect()) {
                    for (final Object aValue : (Set)value) {
                        ((AbstractSelect)component).select(aValue);
                    }
                } else {
                    ((AbstractSelect)component).select(value);
                }
                ((AbstractField)component).setReadOnly(readOnly);
            }
        } else if (component instanceof Layout) {
            if (component.getParent() instanceof Tabs) {
                final Tabs tabs = (Tabs)component.getParent();
                final Tab tab = tabs.getTab(component);
                tab.setEnabled(component.isEnabled());
                tab.setVisible(component.isVisible());
            } else if (component.getData() instanceof TableData) {
                final TableData tableData = (TableData)component.getData();
                getTableData(tableData);
                putTableData(tableData);
            }
        } else if (component instanceof Component) {
            final Property property = component instanceof Property.Viewer
                ? ((Property.Viewer)component).getPropertyDataSource() : null;
            if (property instanceof MethodProperty) {
                ((MethodProperty)property).fireValueChange();
            } else if (property instanceof ObjectViewPropertyFormatter) {
                ((ObjectViewPropertyFormatter)property).fireValueChange();
            }
            if (component instanceof Form) {
                final Form form = (Form)component;
                final Collection<?> itemPropertyIds = form.getItemPropertyIds();
                for (final Object itemPropertyId : itemPropertyIds) {
                    final Field field = form.getField(itemPropertyId);
                    if (field instanceof Component) {
                        updateComponent((Component)field, null);
                    }
                }
                if (form.getItemDataSource() != null) {
                    form.setItemDataSource(form.getItemDataSource());
                }
            }
        }
        component.setCaption(component.getCaption());
        component.setEnabled(component.isEnabled());
        component.setVisible(component.isVisible());
        Component container = null;
        if (component instanceof Form) {
            container = ((Form)component).getLayout();
        } else if (component instanceof ComponentContainer) {
            container = component;
        }
        if (container != null) {
            final Iterator<Component> components = container.getComponentIterator();
            while (components.hasNext()) {
                final Component aComponent = components.next();
                if (aComponent instanceof Component) {
                    updateComponent((Component)aComponent, null);
                }
            }
            container.requestRepaintAll();
            if (component.getParent() != null) {
                component.getParent().requestRepaint();
            }
        } else {
            component.requestRepaint();
        }
    }

    protected void invokeStarter(final Component layout) {
        final Object object = layout.getData();
        final Method starter = ObjectView.getMethod(object.getClass(), "start");
        if (starter != null) {
            Exception exception = null;
            try {
                if (storage != null) {
                    final Form form = (Form)layout.getComponentIterator().next();
                    final Map<String, ObjectView.FieldInfo> fieldInfoMap = (Map<String, ObjectView.FieldInfo>)form.getData();
                    storage.searchData(object, "startSearch", fieldInfoMap, 0, -1);
                }
                String[] names  = (String[])starter.invoke(object);
                if (names != null) {
                    for (final String name : names) {
                        updateComponent(name);
                    }
                }
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InstantiationException instantiationException) {
                exception = instantiationException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            } catch (final NoSuchMethodException noSuchMethodException) {
                exception = noSuchMethodException;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
        }
    }

    protected Component makeLayout(final Repository repository,
                                   final String namePath,
                                   final Object object,
                                   final Tabs tabs,
                                   final List<ObjectView.FieldInfo> fieldInfoList,
                                   final Map<String, ObjectView.FieldInfo> fieldInfoMap)
        throws ClassNotFoundException, IOException, IllegalAccessException, InstantiationException,
               InvocationTargetException, NoSuchMethodException, SAXException, TransformerException,
               URISyntaxException, WSDLException {
        final Class<?> objectType = object.getClass();
        final Method objectDisabled = ObjectView.getMethod(objectType, "disabled"),
            objectInvisible = ObjectView.getMethod(objectType, "invisible");
        final Boolean layoutOnly = (Boolean)callMethod(object, "layoutOnly");
        final Method layoutTypeMethod = ObjectView.getMethod(objectType, "layoutType");
        ObjectView.LayoutType layoutType = null;
        if (layoutTypeMethod != null) {
            layoutType = (ObjectView.LayoutType)layoutTypeMethod.invoke(object);
        }
        if (layoutType == null) {
            layoutType = ObjectView.LayoutType.HORIZONTAL_LAYOUT;
        }
        Component layout = null;
        switch (layoutType) {
        case CSS_LAYOUT:
            layout = new CssLayout() {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public boolean isEnabled() {
                        return checkFlag(disabledSet, namePath, object, objectDisabled);
                    }

                    @Override
                    public boolean isVisible() {
                        return checkFlag(invisibleSet, namePath, object, objectInvisible);
                    }

                };
            break;
        case FORM_LAYOUT:
            layout = new FormLayout() {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public boolean isEnabled() {
                        return checkFlag(disabledSet, namePath, object, objectDisabled);
                    }

                    @Override
                    public boolean isVisible() {
                        return checkFlag(invisibleSet, namePath, object, objectInvisible);
                    }

                };
            break;
        case GRID_LAYOUT:
            layout = new GridLayout() {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public boolean isEnabled() {
                        return checkFlag(disabledSet, namePath, object, objectDisabled);
                    }

                    @Override
                    public boolean isVisible() {
                        return checkFlag(invisibleSet, namePath, object, objectInvisible);
                    }

                };
            break;
        case HORIZONTAL_LAYOUT:
            layout = new HorizontalLayout() {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public boolean isEnabled() {
                        return checkFlag(disabledSet, namePath, object, objectDisabled);
                    }

                    @Override
                    public boolean isVisible() {
                        return checkFlag(invisibleSet, namePath, object, objectInvisible);
                    }

                };
            break;
        case VERTICAL_LAYOUT:
            layout = new VerticalLayout() {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public boolean isEnabled() {
                        return checkFlag(disabledSet, namePath, object, objectDisabled);
                    }

                    @Override
                    public boolean isVisible() {
                        return checkFlag(invisibleSet, namePath, object, objectInvisible);
                    }

                };
            break;
        }
        layout.setHeight(null);
        layout.setData(object);
        final String name = object.getClass().getSimpleName();
        final Form form
            = makeForm(repository, namePath, object, null, null, null, fieldInfoList, fieldInfoMap, null,
                       layoutOnly != null && layoutOnly.booleanValue() ? layout : null, null,
                       false, false, false, false, false);
        if (form != null) {
            layout.addComponent(form);
        }
        componentMap.put(namePath, layout);
        if (tabs != null) {
            final Tab tab = tabSheet.addTab(layout);
            tab.setCaption(getString(name));
        }
        return layout;
    }

    protected boolean hasWord(final String name,
                              final String word,
                              final boolean only,
                              final boolean ends) {
        final int wordLength = word.length();
        return name.length() > wordLength
            && (name.startsWith(word) || name.startsWith(Character.toUpperCase(word.charAt(0)) + word.substring(1)))
            && (Character.isUpperCase(name.charAt(wordLength)) || !Character.isLetter(name.charAt(wordLength)))
            || only && name.equals(word)
            || ends && name.endsWith(Character.toUpperCase(word.charAt(0)) + word.substring(1));
    }

    protected boolean isText(final String name) {
        return hasWord(name, "text", false, false)
            || hasWord(name, "title", true, false)
            || hasWord(name, "mainTitle", true, false);
    }

    protected String getString(final String name) {
        if (resourceBundle == null) {
            return name;
        }
        try {
            return resourceBundle.getString(name);
        } catch (final MissingResourceException missingResourceException) {
            return name;
        }
    }

    protected String getText(final String name,
                             final Object... arguments) {
        final String pattern = getString(name);
        final MessageFormat messageFormat = new MessageFormat(name, locale);
        return messageFormat.format(pattern, arguments);
    }

    protected boolean checkFlag(final Set<String> set,
                                final String namePath,
                                final Object object,
                                final Method method) {
        boolean flagValue = false;
        if (set != null) {
            flagValue = set.contains(namePath);
        }
        if (method != null) {
            Exception exception = null;
            try {
                final Boolean result = (Boolean)method.invoke(object);
                return !flagValue && !result;
            } catch (final IllegalAccessException illegalAccessException) {
                exception = illegalAccessException;
            } catch (final InvocationTargetException invocationTargetException) {
                exception = invocationTargetException;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
        }
        return !flagValue;
    }

    protected Class getTypeParameter(final Repository repository,
                                     final Class type,
                                     final Object object,
                                     final String namePath)
        throws ClassNotFoundException {
        try {
            final JavaClass javaClass = repository.loadClass(type);
            final ConstantPool constantPool = javaClass.getConstantPool();
            final Constant[] constants = constantPool.getConstantPool();
            for (int index = 0; index < constants.length; index++) {
                final Constant constant = constants[index];
                if (constant instanceof ConstantUtf8) {
                    final String name = ((ConstantUtf8)constant).getBytes();
                    if ("Signature".equals(name)) {
                        final Constant nextConstant = constants[index + 1];
                        String className = null;
                        if (nextConstant instanceof ConstantClass) {
                            className = ((ConstantClass)nextConstant).getBytes(constantPool).replace('/', '.');
                        } else {
                            String signature = ((ConstantUtf8)nextConstant).getBytes();
                            if (signature.equals("()Ljava/util/Iterator<TE;>;")) {
                                return Object.class;
                            }
                            final String signatureString = Utility.signatureToString(signature);
                            String searchString = "<L";
                            int signatureIndex = signatureString.indexOf(searchString);
                            if (signatureIndex == -1) {
                                searchString = "<[L";
                                signatureIndex = signatureString.indexOf(searchString);
                                if (signatureIndex == -1) {
                                    className = "java.lang." + signatureString.substring(0, 1).toUpperCase() + signatureString.substring(1);
                                } else {
                                    className = signatureString.substring(signatureIndex + searchString.length());
                                }
                                return Array.newInstance(getClass().getClassLoader().loadClass(className), 0).getClass();
                            } else {
                                className = signatureString.substring(signatureIndex + searchString.length());
                            }
                        }
                        return getClass().getClassLoader().loadClass(className);
                    }
                }
            }
        } catch (final ClassFormatException exception) {
            throw new ClassFormatException(exception + " from " + object.getClass() + ": " + namePath);
        } catch (final ClassNotFoundException exception) {
            throw new ClassNotFoundException(exception + " from " + object.getClass() + ": " + namePath, exception);
        }
        return null;
    }

    protected Object callMethod(final Object object,
                                final String name)
        throws IllegalAccessException, InvocationTargetException {
        final Method method = ObjectView.getMethod(object.getClass(), name);
        if (method != null) {
            return method.invoke(object);
        }
        return null;
    }

    protected void setSelectValues(final AbstractField select,
                                   final Object values,
                                   final Set<?> selectedItemIds) {
        if (values.getClass().isArray()) {
            final int length = Array.getLength(values);
            for (int index = 0; index < length; index++) {
                final Object aValue = Array.get(values, index);
                select.addItem(aValue);
                if (selectedItemIds != null) {
                    if (selectedItemIds.contains(aValue)) {
                        select.select(aValue);
                    }
                }
                String caption = getString(aValue.toString());
                if (caption == null) {
                    caption = aValue.toString();
                }
                select.setItemCaption(aValue, caption);
            }
        } else {
            final List valuesList = (List)values;
            final Iterator valueItems = valuesList.iterator();
            while (valueItems.hasNext()) {
                final Object aValue = valueItems.next();
                select.addItem(aValue);
                if (selectedItemIds != null) {
                    if (selectedItemIds.contains(aValue)) {
                        select.select(aValue);
                    }
                }
                String caption = getString(aValue.toString());
                if (caption == null) {
                    caption = aValue.toString();
                }
                select.setItemCaption(aValue, caption);
            }
        }
    }

    protected void updateSelect(final AbstractField select,
                                final String namePath)
        throws IllegalAccessException, InvocationTargetException {
        final Object object = select.getData();
        Object values = null;
        if (object.getClass().isArray()) {
            values = object;
        } else {
            final String name = namePath.substring(namePath.lastIndexOf('.') + 1);
            final Method valuesMethod
                = ObjectView.getMethod(object.getClass(),
                            "values" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
            if (valuesMethod != null) {
                values = valuesMethod.invoke(object);
            }
        }
        if (values != null) {
            final Set<Object> selectedItemIds = new HashSet<Object>();
            final Iterator<?> itemIds = select.getItemIds().iterator();
            while (itemIds.hasNext()) {
                Object itemId = itemIds.next();
                if (select.isSelected(itemId)) {
                    selectedItemIds.add(itemId);
                }
            }
            select.removeAllItems();
            setSelectValues(select, values, selectedItemIds);
        }
    }

    protected Object findComponent(final Repository repository,
                                   final Class type,
                                   final Object object,
                                   Object value,
                                   final Class[] componentTypeValue,
                                   final Component[] componentValue,
                                   final String name,
                                   final String namePath,
                                   final ObjectView.FieldInfo fieldInfo,
                                   PropertyDescriptor[] propertyValue)
        throws ClassNotFoundException, IllegalAccessException, InstantiationException, InvocationTargetException {
        AbstractValidator validator = null;
        boolean typeDisabled = false;
        Method valuesMethod = null;
        if (object != null) {
            valuesMethod = ObjectView.getMethod(object.getClass(),
                                     "values" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
        }
        if (value == null && defaultValues != null) {
            value = defaultValues.get(namePath);
            if (value != null) {
                fieldInfo.hasDefault = true;
            }
        }
        Converter aConverter = null;
        String aConversionError = null;
        final boolean makeValidator = componentValue != null && fieldInfo.validator == null && fieldInfo.isEditable;
        if (type.isEnum() || Set.class.isAssignableFrom(type) || valuesMethod != null) {
            Class componentType = null;
            final boolean isMultiSelect = Set.class.isAssignableFrom(type);
            if (isMultiSelect) {
                if (componentTypeValue != null) {
                    componentTypeValue[0] = Set.class;
                }
                if (value == null && !fieldInfo.isOptional) {
                    value = type.newInstance();
                }
                componentType = getTypeParameter(repository, type, object, fieldInfo.namePath);
            } else {
                componentType = type;
            }
            final Object enumConstants = componentType.getEnumConstants();
            Object values = enumConstants;
            if (values == null) {
                if (valuesMethod != null) {
                    values = valuesMethod.invoke(object);
                }
            }
            if (values != null && !isMultiSelect && value == null && !fieldInfo.isOptional) {
                if (values.getClass().isArray()) {
                    final int length = Array.getLength(values);
                    if (length > 0) {
                        value = Array.get(values, 0);
                    }
                } else {
                    final List valuesList = (List)values;
                    if (!valuesList.isEmpty()) {
                        value = valuesList.get(0);
                    }
                }
            }
            if (componentValue != null) {
                AbstractSelect select = null;
                final boolean isGroup = hasWord(name, "group", false, false);
                if (isGroup) {
                    select = new RadioButtonGroup() {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getLabel() {
                                return getString(name);
                            }

                            @Override
                            public boolean isEnabled() {
                                return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                            }

                            @Override
                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);

                            }

                        };
                    select.setMultiSelect(isMultiSelect);
                } else if (isMultiSelect) {
                    select = new CheckboxGroup() {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getCaption() {
                                return getString(name);
                            }

                            @Override
                            public boolean isEnabled() {
                                return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                            }

                            @Override
                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);

                            }

                        };
                } else {
                    select = new ComboBox() {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getCaption() {
                                return getString(name);
                            }

                            @Override
                            public boolean isEnabled() {
                                return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                            }

                            @Override
                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);

                            }

                        };
                }
                select.setData(enumConstants != null ? enumConstants : object);
                if (values != null) {
                    Set selectedItemIds = null;
                    if (value instanceof Set) {
                        selectedItemIds = (Set)value;
                    } else {
                        selectedItemIds = new HashSet();
                        selectedItemIds.add(value);
                    }
                    setSelectValues(select, values, selectedItemIds);
                }
                if (fieldInfo.isLocale || fieldInfo.isTheme) {
                    select.setNullSelectionAllowed(false);
                }
                componentValue[0] = select;
                if (!fieldInfo.isLocale) {
                    selectMap.put(fieldInfo.namePath, select);
                }
                if (propertyValue != null) {
                    propertyValue[0] = isMultiSelect ? new MethodProperty<Set>(Set.class, object, fieldInfo.accessor, fieldInfo.mutator) : new MethodProperty<Object>(Object.class, object, fieldInfo.accessor, fieldInfo.mutator);
                }
            }
        } else if (Boolean.class.equals(type) || Boolean.TYPE.equals(type)) {
            if (componentValue != null) {
                componentValue[0] = new Checkbox() {
                        private final static long serialVersionUID = 0L;

                        @Override
                        public String getCaption() {
                            return getString(name);
                        }

                        @Override
                        public boolean isEnabled() {
                            return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                        }

                        @Override
                        public boolean isVisible() {
                            return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                        }

                    };
                if (propertyValue != null) {
                    propertyValue[0] = new MethodProperty<Boolean>(Boolean.class, object, fieldInfo.accessor, fieldInfo.mutator);
                }
            }
            if (value == null) {
                value = Boolean.FALSE;
            }
        } else if (Calendar.class.isAssignableFrom(type) || Date.class.isAssignableFrom(type)) {
            if (componentValue != null) {
                final DatePicker datePicker
                    = new DatePicker() {
                        private final static long serialVersionUID = 0L;

                        @Override
                        public String getCaption() {
                            return getString(name);
                        }

                        @Override
                        public boolean isEnabled() {
                            return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                        }

                        @Override
                        public boolean isVisible() {
                            return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                        }

                    };
                final Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.MILLISECOND, 0);
                if (java.sql.Date.class.equals(type)) {
                    calendar.set(Calendar.HOUR, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    calendar.set(Calendar.MILLISECOND, 0);
                    datePicker.setResolution(DatePicker.RESOLUTION_DAY);
                    if (value == null) {
                        value = new java.sql.Date(System.currentTimeMillis());
                    }
                } else {
                    datePicker.setResolution(DatePicker.RESOLUTION_SEC);
                    if (value == null) {
                        value = calendar.getTime();
                    }
                }
                componentValue[0] = datePicker;
                if (propertyValue != null) {
                    if (Calendar.class.isAssignableFrom(type)) {
                        propertyValue[0] = new CalendarMethodProperty(object, fieldInfo);
                    } else {
                        propertyValue[0] = new DateMethodProperty(object, fieldInfo);
                    }
                }
            }
        } else if (Character.class.equals(type) || Character.TYPE.equals(type)) {
            if (value == null) {
                value = '0';
            }
            if (makeValidator) {
                aConverter = ObjectView.characterConverter;
                aConversionError = "Invalid character value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Character>(Character.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (Byte.class.equals(type) || Byte.TYPE.equals(type)) {
            if (value == null) {
                value = (byte)0;
            }
            if (makeValidator) {
                aConverter = ObjectView.byteConverter;
                aConversionError = "Invalid byte value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Byte>(Byte.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (Short.class.equals(type) || Short.TYPE.equals(type)) {
            if (value == null) {
                value = (short)0;
            }
            if (makeValidator) {
                aConverter = ObjectView.shortConverter;
                aConversionError = "Invalid short value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Short>(Short.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (Integer.class.equals(type) || Integer.TYPE.equals(type)) {
            if (value == null) {
                value = 0;
            }
            if (makeValidator) {
                aConverter = ObjectView.integerConverter;
                aConversionError = "Invalid integer value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Integer>(Integer.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (Long.class.equals(type) || Long.TYPE.equals(type)) {
            if (value == null) {
                value = 0L;
            }
            if (makeValidator) {
                aConverter = ObjectView.longConverter;
                aConversionError = "Invalid long value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Long>(Long.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (Float.class.equals(type) || Float.TYPE.equals(type)) {
            if (value == null) {
                value = 0.0f;
            }
            if (makeValidator) {
                aConverter = ObjectView.floatConverter;
                aConversionError = "Invalid float value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Float>(Float.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (Double.class.equals(type) || Double.TYPE.equals(type)) {
            if (value == null) {
                value = 0.0;
            }
            if (makeValidator) {
                aConverter = ObjectView.doubleConverter;
                aConversionError = "Invalid double value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<Double>(Double.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (BigDecimal.class.equals(type)) {
            if (value == null) {
                value = BigDecimal.valueOf(0L);
            }
            if (makeValidator) {
                aConverter = ObjectView.bigDecimalConverter;
                aConversionError = "Invalid big decimal value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<BigDecimal>(BigDecimal.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (BigInteger.class.equals(type)) {
            if (value == null) {
                value = BigInteger.valueOf(0L);
            }
            if (makeValidator) {
                aConverter = ObjectView.bigIntegerConverter;
                aConversionError = "Invalid big integer value";
            }
            if (propertyValue != null) {
                propertyValue[0] = new MethodProperty<BigInteger>(BigInteger.class, object, fieldInfo.accessor, fieldInfo.mutator);
            }
        } else if (fieldInfo.isLink) {
            if (value == null) {
                value = object;
            }
            if (componentValue != null) {
                Object componentObject = null;
                if (fieldInfo.accessor != null) {
                    componentObject = fieldInfo.accessor.invoke(object);
                } else {
                    componentObject = object;
                }
                final String linkName = (String)callMethod(componentObject, "getName");
                final Method navigator = ObjectView.getMethod(type, "navigate");
                Component linkComponent = null;
                if (navigator != null) {
                    final Button button = new Button() {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getCaption() {
                                if (linkName != null) {
                                    return getString(linkName);
                                }
                                return null;
                            }

                            @Override
                            public boolean isEnabled() {
                                return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                            }

                            @Override
                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                            }

                        };
                    button.addClickListener(new NavigatorListener(componentObject, navigator));
                    button.setStyleName(BaseTheme.BUTTON_LINK);
                    linkComponent = button;
                    typeDisabled = true;
                } else {
                    final RouterLink link = new RouterLink() {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getCaption() {
                                if (linkName != null) {
                                    return getString(linkName);
                                }
                                return null;
                            }

                            @Override
                            public boolean isEnabled() {
                                return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                            }

                            @Override
                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                            }

                        };
                    final String source = (String)callMethod(componentObject, "getSource");
                    if (source != null) {
                        link.setResource(new ExternalResource(source));
                    }
                    final String targetName = (String)callMethod(componentObject, "getTarget");
                    if (targetName != null) {
                        link.setTargetName(targetName);
                    }
                    linkComponent = link;
                }
                componentValue[0] = linkComponent;
            }
        } else if (!type.isPrimitive()
                   && Component.class.isAssignableFrom(type)) {
            Object componentObject = null;
            if (fieldInfo.accessor != null) {
                componentObject = fieldInfo.accessor.invoke(object);
            } else {
                componentObject = object;
            }
            if (value == null) {
                value = componentObject;
            }
            if (componentValue != null) {
                componentValue[0] = (Component)componentObject;
            }
            fieldInfo.isCustom = true;
            fieldInfo.isEditable = true;
            typeDisabled = true;
        }
        if (componentValue != null) {
            if (componentValue[0] == null) {
                if (isText(name)) {
                    final Text text = new Text() {
                            private final static long serialVersionUID = 0L;

                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                            }

                        };
                    if (hasWord(name, "mainTitle", true, false)) {
                        text.setStyleName(Reindeer.LABEL_H1);
                    } else if (hasWord(name, "title", true, false)) {
                        text.setStyleName(Reindeer.LABEL_H2);
                    }
                    componentValue[0] = text;
                } else if (!fieldInfo.isEditable) {
                    final Text text = new Text() {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getCaption() {
                                return getString(name);
                            }

                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                            }

                        };
                    componentValue[0] = text;
                } else {
                    final Converter converter = aConverter;
                    final String conversionError = aConversionError;
                    final Component textField = hasWord(name, "password", true, true)
                        ? new PasswordField() {
                                private final static long serialVersionUID = 0L;

                                @Override
                                public String getCaption() {
                                    return getString(name);
                                }

                                @Override
                                public boolean isEnabled() {
                                    return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                                }

                                @Override
                                public boolean isVisible() {
                                    return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                                }

                            }
                        : new TextField() {
                                private final static long serialVersionUID = 0L;

                                @Override
                                public String getCaption() {
                                    return getString(name);
                                }

                                @Override
                                public boolean isEnabled() {
                                    return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                                }

                                @Override
                                public boolean isVisible() {
                                    return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                                }

                                @Override
                                public Converter getConverter() {
                                    if (converter != null) {
                                        return converter;
                                    }
                                    return super.getConverter();
                                }

                                @Override
                                public String getConversionError() {
                                    if (conversionError != null) {
                                        return getString(conversionError);
                                    }
                                    return super.getConversionError();
                                }

                            };
                    textField.setNullRepresentation("");
                    if (fieldInfo.validator != null) {
                        validator = new ObjectViewValidator(object, fieldInfo.validator);
                    }
                    if (validator != null) {
                        textField.addValidator(validator);
                    }
                    componentValue[0] = textField;
                }
                if (propertyValue != null && propertyValue[0] == null) {
                    propertyValue[0] = new MethodProperty<String>(String.class, object, fieldInfo.accessor, fieldInfo.mutator);
                }
            }
            final Component component = componentValue[0];
            component.setCaption(component.getCaption());
            component.setEnabled(component.isEnabled());
            component.setVisible(component.isVisible());
        }
        if (typeDisabled) {
            return null;
        }
        if (value == null && !fieldInfo.isOptional) {
            try {
                value = type.newInstance();
            } catch (final IllegalAccessException illegalAccessException) {
                try {
                    Method newInstance = type.getMethod("getInstance");
                    value = newInstance.invoke(null);
                } catch (final NoSuchMethodException noSuchMethodException) {}
            }
        }
        if (componentTypeValue != null) {
            if (componentTypeValue[0] == null) {
                if (value != null) {
                    componentTypeValue[0] = value.getClass();
                } else {
                    componentTypeValue[0] = type;
                }
            }
        }
        return value;
    }

    protected FormLayout makeForm(final String namePath,
                                  final Object object,
                                  final Class<?> objectType) {
        final Method objectDisabled = ObjectView.getMethod(objectType, "disabled"),
            objectInvisible = ObjectView.getMethod(objectType, "invisible");
        final FormLayout form = new FormLayout() {
                private final static long serialVersionUID = 0L;

                @Override
                public boolean isEnabled() {
                    return checkFlag(disabledSet, namePath, object, objectDisabled);
                }

                @Override
                public boolean isVisible() {
                    return checkFlag(invisibleSet, namePath, object, objectInvisible);
                }

            };
        form.setImmediate(true);
        return form;
    }

    protected void checkServiceFieldInfo(final String name,
                                         final Map<String, ObjectView.FieldInfo> fieldInfoMap,
                                         final ObjectView.FieldInfo fieldInfo) {
        final ObjectView.FieldInfo serviceFieldInfo = fieldInfoMap.get(name);
        if (serviceFieldInfo != null) {
            if (fieldInfo.isRequest) {
                serviceFieldInfo.requestFieldInfo = fieldInfo;
            } else {
                serviceFieldInfo.responseFieldInfo = fieldInfo;
            }
        }
    }

    protected <T> T getModelParameter(final Class objectType,
                                      final Object object,
                                      final String name)
        throws IllegalAccessException, InvocationTargetException {
        final Method method = object != null ? ObjectView.getMethod(objectType, "model" + name) : null;
        return method != null ? (T)method.invoke(object) : null;
    }

    protected FormLayout makeForm(final Repository repository,
                                  final String namePath,
                                  final Object object,
                                  Class<?> objectType,
                                  final List<String> nameList,
                                  final Binder binder,
                                  final List<ObjectView.FieldInfo> fieldInfoList,
                                  final Map<String, ObjectView.FieldInfo> fieldInfoMap,
                                  final Map<String, ObjectView.FieldInfo> formFieldInfoMap,
                                  final Component container,
                                  final FormClickListener topFormClickListener,
                                  final boolean inModelMethod,
                                  final boolean modelOnly,
                                  final boolean isReadOnly,
                                  final boolean isInnerForm,
                                  final boolean isInnerTable)
        throws ClassNotFoundException, IOException, IllegalAccessException,
               InstantiationException, InvocationTargetException, NoSuchMethodException,
               SAXException, TransformerException, URISyntaxException, WSDLException {
        String namePathBase = namePath;
        if (!"".equals(namePathBase)) {
            namePathBase += ".";
        }
        if (objectType == null) {
            objectType = object.getClass();
        }
        Form form = null;
        FormClickListener formClickListener = null;
        if (binder == null && container == null && !modelOnly) {
            form = makeForm(namePath, object, objectType);
            formClickListener = new FormClickListener(fieldInfoMap, object, form);
            final Method layoutTypeMethod = ObjectView.getMethod(objectType, "layoutType");
            if (layoutTypeMethod != null) {
                final ObjectView.LayoutType layoutType = (ObjectView.LayoutType)layoutTypeMethod.invoke(object);
                if (layoutType != null) {
                    final AbstractLayout layout = layoutType.getType().newInstance();
                    form.setLayout(layout);
                }
            }
            if (topFormClickListener != null) {
                topFormClickListener.addSubFormClickListener(formClickListener);
            }
        }
        if (form != null) {
            final String textNamePath = namePath + ".";
            final Text text = new Text(new StringProperty(namePath.substring(namePath.lastIndexOf('.') + 1))) {
                    private final static long serialVersionUID = 0L;

                    public boolean isVisible() {
                        return checkFlag(invisibleSet, textNamePath, object, null);
                    }

                };
            componentMap.put(labelNamePath, text);
            form.getLayout().addComponent(label);
        }
        final Method methods[] = objectType.getMethods();
        JavaClass javaClass = repository.loadClass(objectType);
        final JavaClass[] superClasses = javaClass.getSuperClasses();
        boolean hasField = false;
        for (int superClassIndex = 0;;) {
            final org.apache.bcel.classfile.Method[] classMethods = javaClass.getMethods();
            for (final org.apache.bcel.classfile.Method classMethod : classMethods) {
                if (processMethod(repository, object, objectType, nameList, binder,
                                  fieldInfoList, fieldInfoMap, formFieldInfoMap, container,
                                  inModelMethod, modelOnly, isReadOnly, isInnerForm, isInnerTable,
                                  namePathBase, methods, form, formClickListener, classMethod, javaClass)) {
                    hasField = true;
                }
            }
            if (superClassIndex < superClasses.length) {
                JavaClass superClass = superClasses[superClassIndex++];
                if (!superClass.getPackageName().equals(javaClass.getPackageName())) {
                    break;
                }
                javaClass = superClass;
            } else {
                break;
            }
        }
        if (formClickListener != null) {
            formClickListener.putData();
        }
        if (form != null) {
            componentMap.put(namePath, form);
            if (!hasField) {
                return null;
            }
            form.setData(fieldInfoMap);
        }
        return form;
    }

    protected boolean processMethod(final Repository repository,
                                    final Object object,
                                    final Class<?> objectType,
                                    final List<String> nameList,
                                    final Binder binder,
                                    final List<ObjectView.FieldInfo> fieldInfoList,
                                    final Map<String, ObjectView.FieldInfo> fieldInfoMap,
                                    final Map<String, ObjectView.FieldInfo> formFieldInfoMap,
                                    final Component container,
                                    final boolean inModelMethod,
                                    final boolean modelOnly,
                                    final boolean isReadOnly,
                                    final boolean isInnerForm,
                                    final boolean isInnerTable,
                                    final String namePathBase,
                                    final Method methods[],
                                    final FormLayout form,
                                    final FormClickListener formClickListener,
                                    final org.apache.bcel.classfile.Method classMethod,
                                    final JavaClass javaClass)
        throws ClassNotFoundException, IOException, IllegalAccessException,
               InstantiationException, InvocationTargetException, NoSuchMethodException,
               SAXException, TransformerException, URISyntaxException, WSDLException {
        if (!classMethod.isPublic()) {
            return false;
        }
        final String methodName = classMethod.getName();
        if ("themes".equals(methodName)) {
            if (defaultLocale == null) {
                final Method themes = objectType.getMethod(methodName, String[].class);
                themes.invoke(object, new Object[] {getThemes()});
            }
            return true;
        }
        if (methodName.startsWith("<")
            || "navigate".equals(methodName) || "start".equals(methodName)
            || "layoutType".equals(methodName) || "layoutOnly".equals(methodName)
            || "storageType".equals(methodName) || "storageDirectory".equals(methodName)
            || "defaultValues".equals(methodName)
            || "disabledSet".equals(methodName) || "invisibleSet".equals(methodName)
            || "toString".equals(methodName)
            || hasWord(methodName, "model", false, false)
            || hasWord(methodName, "namespace", true, false)
            || hasWord(methodName, "client", false, false)
            || hasWord(methodName, "edit", false, false)
            || hasWord(methodName, "id", true, false)
            || hasWord(methodName, "disabled", true, false) || hasWord(methodName, "invisible", true, false)
            || hasWord(methodName, "width", true, true) || hasWord(methodName, "height", true, true)
            || hasWord(methodName, "values", false, false) || hasWord(methodName, "icon", false, false)
            || hasWord(methodName, "arguments", false, false)) {
            return false;
        }
        Method method = null;
        Class type = null;
        boolean writeOnly = hasWord(methodName, "set", false, false);
        if (writeOnly) {
            String fieldName = methodName.substring(3);
            try {
                objectType.getMethod("get" + fieldName);
                return false;
            } catch (final NoSuchMethodException ex) {}
        } else {
            if (classMethod.getArgumentTypes().length > 0) {
                return false;
            }
            method = objectType.getMethod(methodName);
            type = method.getReturnType();
        }
        final ObjectView.FieldInfo fieldInfo = new ObjectView.FieldInfo();
        ObjectViewWebModel objectViewWebModel = null;
        String baseName = null, fieldName = null, name = null;
        boolean isModel = false, isModelMethod = false;
        if ((type != null && hasWord(methodName, "get", false, false)) || writeOnly) {
            isModelMethod = methodName.endsWith("Store") || methodName.endsWith("Search")
                || methodName.endsWith("Remove")
                || methodName.endsWith("SearchBegin") || methodName.endsWith("SearchEnd");
            fieldName = methodName.substring(3);
            checkNamespace(object, objectType, fieldName, fieldInfo);
            name = Character.toLowerCase(methodName.charAt(3)) + methodName.substring(4);
            if (hasWord(methodName, "model", false, true)) {
                final String modelName = fieldName.substring(0, fieldName.length() - "Model".length());
                objectViewWebModel
                    = ObjectViewWebModel.getObjectViewWebModel(this,
                                                               (String)getModelParameter(objectType, object, modelName + "WsdlURI"),
                                                               (String)getModelParameter(objectType, object, modelName + "WebServiceName"),
                                                               (String)getModelParameter(objectType, object, modelName + "WebServicePort"),
                                                               (String)getModelParameter(objectType, object, modelName + "WebOperationName"));
                type = objectViewWebModel.getModelClass();
            } else if (type == null) {
                return false;
            }
            if (type.isEnum()) {
                fieldInfo.enumType = type;
            }
            fieldInfo.type = type;
            fieldInfo.isRequest = fieldName.endsWith("Request");
            fieldInfo.isResponse = fieldName.endsWith("Response");
            if (fieldInfo.isRequest || fieldInfo.isResponse) {
                isModelMethod |= true;
                final String serviceName = fieldInfo.isRequest
                    ? name.substring(0, name.length() - "Request".length())
                    : name.substring(0, name.length() - "Response".length());
                checkServiceFieldInfo(serviceName + "Retrieve", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "Update", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "Add", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "Delete", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "Call", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "ClientRetrieve", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "ClientUpdate", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "ClientAdd", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "ClientDelete", fieldInfoMap, fieldInfo);
                checkServiceFieldInfo(serviceName + "ClientCall", fieldInfoMap, fieldInfo);
                baseName = serviceName;
            }
            if (fieldName.endsWith("Fault")) {
                isModelMethod |= true;
            }
            fieldInfo.isArray = type.isArray();
            fieldInfo.isList = List.class.isAssignableFrom(type);
            fieldInfo.isLink = !type.isPrimitive() && hasWord(name, "link", true, false);
            int nameIndex = fieldInfo.isLink ? "link".length() : 0;
            fieldInfo.isForm = hasWord(name.substring(nameIndex), "form", false, false);
            if (fieldInfo.isForm) {
                nameIndex += "form".length();
            }
            fieldInfo.isOptional = hasWord(name.substring(nameIndex), "optional", false, false);
            if (fieldInfo.isOptional) {
                nameIndex += "optional".length();
            }
            fieldInfo.isReadOnly = hasWord(name.substring(nameIndex), "readOnly", false, false);
            if (fieldInfo.isReadOnly) {
                nameIndex += "readOnly".length();
            }
            fieldInfo.isSimple = isSimple(name, type, object);
            fieldInfo.isLocale = "locale".equals(name);
            fieldInfo.isTheme = "theme".equals(name);
            Class parameterType = null;
            if (objectViewWebModel != null) {
                parameterType = Object.class;
            } else if (Set.class.isAssignableFrom(type)) {
                parameterType = Set.class;
            } else {
                parameterType = type;
            }
            try {
                fieldInfo.mutator = objectType.getMethod("set" + fieldName, parameterType);
                fieldInfo.isEditable = !isReadOnly && !fieldInfo.isReadOnly && !fieldInfo.isResponse;
            } catch (final NoSuchMethodException ex) {
                if (methodName.endsWith("Store") || methodName.endsWith("Remove")) {
                    fieldInfo.isEditable = true;
                }
            }
            try {
                fieldInfo.editor = objectType.getMethod("edit" + fieldName, parameterType);
            } catch (final NoSuchMethodException ex) {
                fieldInfo.editor = ObjectView.getMethod(methods, "edit" + fieldName);
            }
            fieldInfo.isVolatile = isModelMethod || hasWord(name.substring(nameIndex), "volatile", false, false) || isText(name) || !fieldInfo.isEditable;
            if (fieldInfo.isEditable) {
                try {
                    fieldInfo.validator = objectType.getMethod("validate" + fieldName, Object.class);
                } catch (final NoSuchMethodException ex) {}
            }
            fieldInfo.accessor = method;
            if (!(method != null ? method : fieldInfo.mutator).getDeclaringClass()
                .getName().equals(javaClass.getClassName())) {
                return false;
            }
            if (hasWord(name, "storage", false, false) || hasWord(name, "model", false, false)) {
                isModel = true;
            } else if (!isText(name) && !fieldInfo.isForm
                       && binder != null && !isModelMethod && !modelOnly
                       && fieldInfo.isSimple) {
                final Class[] componentTypeValue = new Class[1];
                Object defaultValue
                    = findComponent(repository, type, null, null, componentTypeValue,
                                    null, name, namePathBase + name, fieldInfo, null);
                if (Character.class.equals(componentTypeValue[0])
                    || Character.TYPE.equals(componentTypeValue[0])) {
                    componentTypeValue[0] = String.class;
                    if (defaultValue != null) {
                        defaultValue = defaultValue.toString();
                    }
                }
                if (String.class.equals(componentTypeValue[0])) {
                    defaultValue = null;
                }
                indexedContainer.addContainerProperty(name, componentTypeValue[0], defaultValue);
                if (nameList != null) {
                    nameList.add(name);
                }
            }
            fieldInfo.isAttribute = name.endsWith("Attribute");
            if (fieldInfoMap != null && !isText(name)) {
                ObjectView.FieldInfo currentFieldInfo = fieldInfoMap.get(name);
                if (currentFieldInfo != null && currentFieldInfo.executor != null) {
                    fieldInfo.executorFieldInfo = currentFieldInfo;
                }
                fieldInfoMap.put(name, fieldInfo);
                typeFieldInfoMap.put(type.getName(), fieldInfo);
            }
        } else {
            if (!method.getDeclaringClass().getName().equals(javaClass.getClassName())) {
                return false;
            }
            fieldName = Character.toUpperCase(methodName.charAt(0)) + methodName.substring(1);
            name = methodName;
            fieldInfo.executor = method;
            if (methodName.endsWith("Retrieve") || methodName.endsWith("Update")
                || methodName.endsWith("Add") || methodName.endsWith("Delete")
                || methodName.endsWith("Call")) {
                final String direction = methodName.endsWith("ClientRetrieve")
                    || methodName.endsWith("ClientUpdate") || methodName.endsWith("ClientAdd")
                    || methodName.endsWith("ClientDelete") || methodName.endsWith("ClientCall") ? "Client" : "";
                if ("".equals(direction)) {
                    isModelMethod |= true;
                }
                final String serviceName = methodName.endsWith("Retrieve")
                    ? name.substring(0, name.length() - direction.length() - "Retrieve".length())
                    : methodName.endsWith("Update")
                    ? name.substring(0, name.length() - direction.length() - "Update".length())
                    : methodName.endsWith("Add")
                    ? name.substring(0, name.length() - direction.length() - "Add".length())
                    : methodName.endsWith("Delete")
                    ? name.substring(0, name.length() - direction.length() - "Delete".length())
                    : name.substring(0, name.length() - direction.length() - "Call".length());
                if (serviceName.endsWith("Model")) {
                    final ObjectView.FieldInfo modelFieldInfo = fieldInfoMap.get(serviceName);
                    fieldInfo.clientFieldInfo = modelFieldInfo.fieldInfoMap.get("_" + Character.toUpperCase(serviceName.charAt(0)) + serviceName.substring(1, serviceName.length() - "Model".length()) + methodName.substring(serviceName.length()));
                } else {
                    final ObjectView.FieldInfo requestFieldInfo = fieldInfoMap.get(serviceName + "Request");
                    if (requestFieldInfo != null) {
                        fieldInfo.requestFieldInfo = requestFieldInfo;
                    }
                    final ObjectView.FieldInfo responseFieldInfo = fieldInfoMap.get(serviceName + "Response");
                    if (responseFieldInfo != null) {
                        fieldInfo.responseFieldInfo = responseFieldInfo;
                    }
                }
                fieldInfo.isClient = "Client".equals(direction);
            }
            if (fieldInfoMap != null) {
                ObjectView.FieldInfo currentFieldInfo = fieldInfoMap.get(name);
                if (currentFieldInfo != null && currentFieldInfo.executor == null) {
                    currentFieldInfo.executorFieldInfo = fieldInfo;
                } else {
                    fieldInfoMap.put(name, fieldInfo);
                    typeFieldInfoMap.put(type.getName(), fieldInfo);
                }
            }
            try {
                fieldInfo.editor = objectType.getMethod("edit" + fieldName);
            } catch (final NoSuchMethodException ex) {
                fieldInfo.editor = ObjectView.getMethod(methods, "edit" + fieldName);
            }
        }
        if (fieldInfoList != null) {
            fieldInfoList.add(fieldInfo);
        }
        fieldInfo.object = object;
        fieldInfo.name = baseName != null ? baseName : name;
        fieldInfo.namePath = namePathBase + name;
        fieldInfo.disabled = ObjectView.getMethod(objectType, "disabled" + fieldName);
        fieldInfo.invisible = ObjectView.getMethod(objectType, "invisible" + fieldName);
        fieldInfo.formFieldInfoMap = formFieldInfoMap;
        if (storage != null) {
            fieldInfo.property = storage.makeProperty(name, objectType);
        }
        final Component component
            = (Component)makeComponent(repository, form, name, namePathBase + name, type, object,
                                               formClickListener, fieldInfo, fieldInfoMap, formFieldInfoMap,
                                               inModelMethod || isModelMethod,
                                               isModel || modelOnly || isModelMethod
                                               || indexedContainer != null || writeOnly, false,
                                               isInnerForm, isInnerTable);
        if (component != null) {
            if (object != null) {
                final String width = (String)callMethod(object, name + "Width");
                if (width != null) {
                    component.setWidth(width);
                }
                final String height = (String)callMethod(object, name + "Height");
                if (height != null) {
                    component.setHeight(height);
                }
            }
            if (container != null) {
                componentMap.put(namePathBase + name, component);
                container.addComponent(component);
                return true;
            }
            if (component instanceof Field && !isInnerForm) {
                form.addField(name, (Field)component);
            } else {
                form.getLayout().addComponent(component);
            }
            return true;
        }
        return false;
    }

    protected Component makeTable(final Repository repository,
                                  final FormLayout form,
                                  final String name,
                                  final String namePath,
                                  final Object object,
                                  final Class elementType,
                                  final List<String> nameList,
                                  final List<Object> objectList,
                                  final FormClickListener formClickListener,
                                  final ObjectView.FieldInfo fieldInfo,
                                  final boolean isSingle,
                                  final boolean isFormTable,
                                  final boolean isInnerTable)
        throws IllegalAccessException, InvocationTargetException {
        final VerticalLayout verticalLayout = new VerticalLayout() {
                private final static long serialVersionUID = 0L;

                @Override
                public boolean isVisible() {
                    return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                }

            };
        verticalLayout.setHeight(null);
        final Grid grid = new Grid() {
                private final static long serialVersionUID = 0L;

                @Override
                public String getColumnHeader(Object propertyId) {
                    return getString(name + "." + propertyId);
                }

                @Override
                public boolean isEnabled() {
                    return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                }

                @Override
                protected String formatPropertyValue(Object rowId, Object colId, Property property) {
                    final Class type = property.getType();
                    if (Date.class.isAssignableFrom(type)) {
                        return getDateFormat(type).format(property.getValue());
                    }
                    return super.formatPropertyValue(rowId, colId, property);
                }

            };
        final String textNamePath = namePath + ".";
        final Text text = new Text(new StringProperty(name)) {
                    private final static long serialVersionUID = 0L;

                    public boolean isVisible() {
                        return checkFlag(invisibleSet, textNamePath, object, null);
                    }

                };
        componentMap.put(labelNamePath, text);
        verticalLayout.addComponent(label);
        table.setContainerDataSource(indexedContainer);
        table.setVisibleColumns(nameList.toArray(new Object[nameList.size()]));
        TableData tableData = null;
        if (fieldInfo.isEditable || isFormTable) {
            table.setEditable(true);
        }
        if (fieldInfo.isEditable) {
            table.setImmediate(true);
            table.setSelectable(true);
            final TableClickListener tableClickListener
                = new TableClickListener();
            final HorizontalLayout horizontalLayout
                = new HorizontalLayout();
            horizontalLayout.setHeight(null);
            final Button addButton = new Button("", tableClickListener) {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public String getCaption() {
                        return getString("add");
                    }

                },
                removeButton = new Button("", tableClickListener) {
                        private final static long serialVersionUID = 0L;

                        @Override
                        public String getCaption() {
                            return getString("remove");
                        }
                    };
            addButton.setCaption(addButton.getCaption());
            removeButton.setCaption(removeButton.getCaption());
            componentMap.put("add", addButton);
            componentMap.put("remove", removeButton);
            horizontalLayout.addComponent(addButton);
            horizontalLayout.addComponent(removeButton);
            verticalLayout.addComponent(horizontalLayout);
            tableData = tableClickListener;
            tableClickListener.removeButton = removeButton;
        } else {
            tableData = new TableData();
        }
        if (isFormTable) {
            table.setTableFieldFactory(new ObjectViewFormTableFieldFactory(repository, name, namePath, tableData,
                                                                           formClickListener, !fieldInfo.isEditable));
        } else {
            table.setTableFieldFactory(new ObjectViewTableFieldFactory(repository, namePath, tableData,
                                                                       formClickListener, isSingle));
        }
        formClickListener.tableDataList.add(tableData);
        tableData.table = table;
        tableData.dataList = objectList;
        tableData.dataMap = new HashMap<Object, Object>();
        tableData.elementType = elementType;
        tableData.isSingle = isSingle;
        tableData.isFormTable = isFormTable;
        tableData.fieldInfoMap = fieldInfo.fieldInfoMap;
        tableData.namePath = namePath;
        verticalLayout.setData(tableData);
        verticalLayout.addComponent(table);
        componentMap.put(namePath, verticalLayout);
        return verticalLayout;
    }

    protected boolean isSimple(final String name,
                               final Class type,
                               final Object object) {
        if (type.isPrimitive() || type.isEnum() || Set.class.isAssignableFrom(type)
            || !type.isPrimitive() && hasWord(name, "link", true, false)) {
            return true;
        }
        if (object != null) {
            final Method valuesMethod
                = ObjectView.getMethod(object.getClass(), "values" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
            if (valuesMethod != null) {
                return true;
            }
        }
        final Package typePackage = type.getPackage();
        if (typePackage == null) {
            return false;
        }
        final String packageName = typePackage.getName();
        return packageName.startsWith("java.") || packageName.startsWith("javax.")
            || packageName.startsWith("com.vaadin.") || packageName.startsWith("org.vaadin.");
    }

    protected StreamResource getResource(final String name) {
        if (name.indexOf(":") != -1) {
            return new StreamResource(name, new InputStreamFactory() {

                    InputStream createInputStream() {
                        return new URL(name).openConnection().getInputStream();
                    }
                });
        }
        return new StreamResource(name, new InputStreamFactory() {

                InputStream createInputStream() {
                    return UI.getCurrent().getClassLoader().getResourceAsStream(name);
                }

            });
    }

    protected void addMenu(final ContextMenu menu,
                           final MenuItem parentMenuItem,
                           final List<?> list)
        throws IllegalAccessException, InvocationTargetException {
        for (Object item : list) {
            final Class itemType = item.getClass();
            final String itemName = (String)callMethod(item, "getName");
            final ComponentEventListener<ClickEvent<MenuItem>> command = new ObjectViewCommand(item);
            final String caption = getString(itemName);
            final MenuItem menuItem
                = parentMenuItem != null ? parentMenuItem.addItem(caption, command)
                : menu.addItem(caption, command);
            menuItem.setDescription(itemName);
            final Method menuMethod = ObjectView.getMethod(itemType, "getMenu");
            if (menuMethod != null) {
                final List itemList = (List)menuMethod.invoke(item);
                if (itemList != null) {
                    addMenu(null, menuItem, itemList);
                }
            }
        }
    }

    protected Component makeComponent(final Repository repository,
                                      final FormLayout form,
                                      final String name,
                                      final String namePath,
                                      final Class type,
                                      final Object object,
                                      final FormClickListener formClickListener,
                                      final ObjectView.FieldInfo fieldInfo,
                                      final Map<String, ObjectView.FieldInfo> fieldInfoMap,
                                      final Map<String, ObjectView.FieldInfo> formFieldInfoMap,
                                      final boolean inModelMethod,
                                      final boolean modelOnly,
                                      final boolean isSingle,
                                      final boolean isInnerForm,
                                      final boolean isInnerTable)
        throws ClassNotFoundException, IOException, IllegalAccessException,
               InstantiationException, InvocationTargetException, NoSuchMethodException,
               SAXException, TransformerException, URISyntaxException, WSDLException {
        final Class<?> objectType = object != null ? object.getClass() : type;
        if (fieldInfo.executor != null) {
            fieldInfo.fieldInfoMap = fieldInfoMap;
            executorFieldInfoMap.put(namePath, fieldInfo);
            if (modelOnly) {
                return null;
            }
            final Method iconMethod
                = ObjectView.getMethod(objectType, "icon" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
            final Button button = new Button("commit") {
                    private final static long serialVersionUID = 0L;

                    @Override
                    public String getCaption() {
                        if (iconMethod == null) {
                            return getString(name);
                        }
                        return null;
                    }

                    @Override
                    public boolean isEnabled() {
                        return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                    }

                    @Override
                    public boolean isVisible() {
                        return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                    }

                };
            button.setEnabled(button.isEnabled());
            button.setVisible(button.isVisible());
            if (iconMethod != null) {
                final String resourceName = (String)iconMethod.invoke(object);
                button.setIcon(getResource(resourceName));
                button.setStyleName(BaseTheme.BUTTON_LINK);
            }
            button.addClickListener(formClickListener);
            formClickListener.executorFieldInfoMap.put(button, fieldInfo);
            if (namePath != null) {
                componentMap.put(namePath, (Component)button);
            }
            form.getLayout().addComponent(button);
            button.setData(fieldInfoMap);
            if (fieldInfo.editor != null) {
                button.addFocusListener(new EditorListener(object, fieldInfo.editor, name + "Search", fieldInfo.isLocale, fieldInfo.isTheme, fieldInfoMap));
            }
            return null;
        }
        if ((!fieldInfo.isList || isSingle) && isSimple(name, type, object)) {
            if (modelOnly) {
                return null;
            }
            final Class[] componentTypeValue = new Class[1];
            final Component[] componentValue = new Component[1];
            Object value = null;
            if (isSingle) {
                value = object;
            } else if (fieldInfo.accessor != null && object != null) {
                value = fieldInfo.accessor.invoke(object);
            }
            if (isInnerTable && !fieldInfo.isEditable && (value == null || "".equals(value))) {
                return null;
            }
            final MethodProperty[] propertyValue = isSingle ? null : new MethodProperty[1];
            final Object defaultValue
                = findComponent(repository, type, object, value, componentTypeValue, componentValue,
                                name, namePath, fieldInfo, propertyValue);
            final Component component = componentValue[0];
            Class componentType = componentTypeValue[0];
            AbstractField field = null;
            if ((componentType != null || fieldInfo.isCustom)
                && component instanceof Field) {
                field = (AbstractField)component;
                if (!fieldInfo.isEditable) {
                    field.setReadOnly(true);
                }
            }
            if (componentType != null) {
                if (fieldInfo.isLocale) {
                    if (defaultLocale == null && fieldInfo.mutator != null && value == null) {
                        final Locale locale = UI.getCurrent().getLocale();
                        fieldInfo.mutator.invoke(object, locale.toString());
                    }
                } else if (fieldInfo.isTheme) {
                    if (defaultLocale == null && fieldInfo.mutator != null && value == null) {
                        String theme = UI.getCurrent().getTheme();
                        if (theme == null) {
                            theme = "reindeer";
                        }
                        fieldInfo.mutator.invoke(object, theme);
                    }
                } else if (fieldInfo.hasDefault || !fieldInfo.isOptional) {
                    if (fieldInfo.mutator != null && value == null) {
                        fieldInfo.mutator.invoke(object, defaultValue);
                    }
                    if (field != null && !Boolean.class.equals(fieldInfo.type) && !Boolean.TYPE.equals(fieldInfo.type)) {
                        field.setRequired(fieldInfo.isEditable);
                    }
                }
                if (fieldInfo.accessor == null) {
                    throw new RuntimeException("Accessor not found in " + name);
                }
                if (component instanceof Property.Viewer) {
                    if (Calendar.class.isAssignableFrom(componentType)) {
                        componentType = Date.class;
                    }
                    if (!isSingle) {
                        if (Character.class.equals(componentType)
                            || String.class.equals(componentType) && isText(name)) {
                            final Method argumentsMethod
                                = ObjectView.getMethod(object.getClass(), "arguments"
                                                       + Character.toUpperCase(name.charAt(0)) + name.substring(1));
                            ((Property.Viewer)component).setPropertyDataSource(new ObjectViewPropertyFormatter(propertyValue[0], componentType, object,
                                                                                                               argumentsMethod));
                        } else {
                            if (Date.class.isAssignableFrom(componentType)) {
                                ((DatePicker)component).setDateFormat(getDateFormat(componentType).toPattern());
                            }
                            ((Property.Viewer)component).setPropertyDataSource(propertyValue[0]);
                        }
                    }
                }
            }
            if (fieldInfo.isEditable) {
                if (field != null) {
                    if (fieldInfo.editor != null && field instanceof Property.ValueChangeNotifier) {
                        ((Property.ValueChangeNotifier)field).addListener(new EditorListener(object, fieldInfo.editor, name + "Search", fieldInfo.isLocale, fieldInfo.isTheme, fieldInfoMap));
                    }
                }
            }
            if (namePath != null) {
                componentMap.put(namePath, component);
            }
            if (form != null && component instanceof Button) {
                form.getLayout().addComponent(component);
                return null;
            }
            return component;
        }
        Object value = null;
        if (fieldInfo.accessor != null && object != null) {
            value = fieldInfo.accessor.invoke(object);
        }
        if (!hasWord(name, "menu", true, true) && value == null) {
            try {
                if (type.isArray()) {
                    value = Array.newInstance(type.getComponentType(), 0);
                } else {
                    value = type.newInstance();
                }
            } catch (final InstantiationException instantiationException) {
                throw new RuntimeException(namePath, instantiationException);
            }
            if (fieldInfo.mutator != null && object != null) {
                fieldInfo.mutator.invoke(object, value);
            }
        }
        if (fieldInfo.isArray || fieldInfo.isList) {
            Class elementType = null;
            if (fieldInfo.isList) {
                if (isInnerTable && !modelOnly && !fieldInfo.isEditable && (value == null || ((List)value).isEmpty())) {
                    return null;
                }
                elementType = getTypeParameter(repository, type, object, fieldInfo.namePath);
            } else {
                if (isInnerTable && !modelOnly && !fieldInfo.isEditable && (value == null || Array.getLength(value) == 0)) {
                    return null;
                }
                elementType = type.getComponentType();
            }
            fieldInfo.elementType = elementType;
            if (fieldInfo.isArray) {
                final List list = new ArrayList();
                final int length = Array.getLength(value);
                for (int index = 0; index < length; index++) {
                    list.add(Array.get(value, index));
                }
                value = list;
            }
            final List<String> nameList = new ArrayList<String>();
            if (hasWord(name, "form", false, false)) {
                final List<ObjectView.FieldInfo> componentFieldInfoList = new ArrayList<ObjectView.FieldInfo>();
                final Map<String, ObjectView.FieldInfo> componentFieldInfoMap
                    = new HashMap<String, ObjectView.FieldInfo>();
                makeForm(repository, namePath, null, elementType, null, null,
                         componentFieldInfoList, componentFieldInfoMap, null, null, formClickListener, true, true,
                         !fieldInfo.isEditable, isInnerForm, isInnerTable);
                fieldInfo.fieldInfoList = componentFieldInfoList;
                fieldInfo.fieldInfoMap = componentFieldInfoMap;
                fieldInfo.valueObject = object;
                final IndexedContainer indexedContainer = new IndexedContainer();
                indexedContainer.addContainerProperty(name, elementType, null);
                nameList.add(name);
                if (namePath != null) {
                    if (storage != null) {
                        fieldInfo.property = storage.makeProperty(name, objectType);
                    }
                }
                if (!modelOnly) {
                    return makeTable(repository, form, name, namePath, object, indexedContainer, elementType,
                                     nameList, (List<Object>)value, formClickListener, fieldInfo,
                                     true, true, isInnerTable);
                }
                return null;
            }
            boolean page = false;
            if (hasWord(name, "tab", true, false) || (page = hasWord(name, "page", true, false))) {
                String namePathBase = namePath;
                if (!"".equals(namePathBase)) {
                    namePathBase += ".";
                }
                Component component = null;
                Tabs tabs = null;
                if (!modelOnly) {
                    tabs = new Tabs();
                    if (page) {
                        tabs.hideTabs(true);
                    }
                    final List list = (List)value;
                    final List<ObjectView.FieldInfo> fieldInfoList = new ArrayList<ObjectView.FieldInfo>();
                    for (Object item : list) {
                        final String itemName = item.getClass().getSimpleName();
                        final List<ObjectView.FieldInfo> componentFieldInfoList
                            = new ArrayList<ObjectView.FieldInfo>();
                        final Map<String, ObjectView.FieldInfo> componentFieldInfoMap
                            = new HashMap<String, ObjectView.FieldInfo>();
                        final Component layout
                            = makeLayout(repository, namePathBase + itemName, item, tabs,
                                         componentFieldInfoList, componentFieldInfoMap);
                        final ObjectView.FieldInfo componentFieldInfo = new ObjectView.FieldInfo();
                        componentFieldInfo.name = name;
                        componentFieldInfo.namePath = namePath;
                        componentFieldInfo.fieldInfoList = componentFieldInfoList;
                        componentFieldInfo.fieldInfoMap = componentFieldInfoMap;
                        checkNamespace(item, fieldInfo.elementType, "", componentFieldInfo);
                        fieldInfoList.add(componentFieldInfo);
                        if (component == null) {
                            component = layout;
                        }
                    }
                    fieldInfo.fieldInfoList = fieldInfoList;
                    tabs.addSelectedChangeListener(new StarterListener());
                }
                if (namePath != null) {
                    if (tabs != null) {
                        componentMap.put(namePath, tabs);
                        tabsMap.put(namePath, tabs);
                    }
                    if (storage != null) {
                        fieldInfo.property = storage.makeProperty(name, objectType);
                    }
                }
                if (component != null) {
                    invokeStarter(component);
                }
                return tabs;
            }
            if (hasWord(name, "link", true, false)) {
                if (modelOnly) {
                    return null;
                }
                final List list = (List)value;
                final Component[] componentValue = new Component[1];
                fieldInfo.accessor = null;
                for (Object item : list) {
                    findComponent(repository, item.getClass(), item, null, null, componentValue,
                                  name, namePath, fieldInfo, null);
                    final Component component = componentValue[0];
                    if (component instanceof Field && !isInnerForm) {
                        form.addField(name, (Field)component);
                    } else {
                        form.getLayout().addComponent(component);
                    }
                }
                return null;
            }
            if (hasWord(name, "menu", true, true)) {
                fieldInfo.isMenu = true;
                if (modelOnly) {
                    return null;
                }
                if (value != null) {
                    final ContextMenu menu = new ContextMenu();
                    menu.setAutoOpen(true);
                    addMenu(menu, null, (List<?>)value);
                    form.getLayout().addComponent(menu);
                    menuMap.put(namePath, menu);
                }
                return null;
            }
            final IndexedContainer indexedContainer = new IndexedContainer();
            if (isSimple(name, elementType, object)) {
                nameList.add(name);
                if (modelOnly) {
                    return null;
                }
                final Class[] componentTypeValue = new Class[1];
                Object defaultValue
                    = findComponent(repository, elementType, null, null,
                                    componentTypeValue, null, name, namePath, fieldInfo, null);
                if (defaultValue instanceof Character) {
                    defaultValue = defaultValue.toString();
                }
                indexedContainer.addContainerProperty(name, componentTypeValue[0], defaultValue);
                final Map<String, ObjectView.FieldInfo> componentFieldInfoMap
                    = new HashMap<String, ObjectView.FieldInfo>();
                componentFieldInfoMap.put(name, fieldInfo);
                fieldInfo.fieldInfoMap = componentFieldInfoMap;
                return makeTable(repository, form, name, namePath, object, indexedContainer, elementType, nameList,
                                 (List<Object>)value, formClickListener, fieldInfo, true, false, isInnerTable);
            }
            final List<ObjectView.FieldInfo> componentFieldInfoList = new ArrayList<ObjectView.FieldInfo>();
            final Map<String, ObjectView.FieldInfo> componentFieldInfoMap
                = new HashMap<String, ObjectView.FieldInfo>();
            makeForm(repository, namePath, null, elementType, nameList, indexedContainer,
                     componentFieldInfoList, componentFieldInfoMap, null, null, formClickListener,
                     inModelMethod, modelOnly, !fieldInfo.isEditable, isInnerForm, isInnerTable);
            fieldInfo.fieldInfoList = componentFieldInfoList;
            fieldInfo.fieldInfoMap = componentFieldInfoMap;
            fieldInfo.valueObject = object;
            if (modelOnly) {
                return null;
            }
            return makeTable(repository, form, name, namePath, object, indexedContainer, elementType, nameList,
                             (List<Object>)value, formClickListener, fieldInfo, false, false, isInnerTable);
        }
        if (hasWord(name, "layout", true, false)) {
            Component component = null;
            if (!modelOnly) {
                final List<ObjectView.FieldInfo> componentFieldInfoList = new ArrayList<ObjectView.FieldInfo>();
                final Map<String, ObjectView.FieldInfo> componentFieldInfoMap = new HashMap<String, ObjectView.FieldInfo>();
                component = makeLayout(repository, namePath, value, null,
                                       componentFieldInfoList, componentFieldInfoMap);
                fieldInfo.fieldInfoList = componentFieldInfoList;
                fieldInfo.fieldInfoMap = componentFieldInfoMap;
            }
            if (namePath != null) {
                if (component != null) {
                    componentMap.put(namePath, component);
                }
                if (storage != null) {
                    fieldInfo.property = storage.makeProperty(name, objectType);
                }
            }
            invokeStarter(component);
            return component;
        }
        if (hasWord(name, "window", true, true)) {
            Component component = null;
            if (!modelOnly) {
                final List<ObjectView.FieldInfo> componentFieldInfoList
                    = new ArrayList<ObjectView.FieldInfo>();
                final Map<String, ObjectView.FieldInfo> componentFieldInfoMap
                    = new HashMap<String, ObjectView.FieldInfo>();
                final Component layout
                    = makeLayout(repository, namePath, value, null,
                                 componentFieldInfoList, componentFieldInfoMap);
                fieldInfo.fieldInfoList = componentFieldInfoList;
                fieldInfo.fieldInfoMap = componentFieldInfoMap;
                if (defaultLocale == null && hasWord(name, "applicationWindow", true, true)) {
                    component = layout;
                } else {
                    final Dialog dialog = new Dialog(layout) {
                            private final static long serialVersionUID = 0L;

                            @Override
                            public String getCaption() {
                                return getString(name);
                            }

                            @Override
                            public boolean isEnabled() {
                                return checkFlag(disabledSet, namePath, object, fieldInfo.disabled);
                            }

                            @Override
                            public boolean isVisible() {
                                return checkFlag(invisibleSet, namePath, object, fieldInfo.invisible);
                            }

                        };
                    component = dialog;
                }
                invokeStarter(layout);
            }
            if (namePath != null) {
                if (component != null) {
                    componentMap.put(namePath, component);
                }
                if (storage != null) {
                    fieldInfo.property = storage.makeProperty(name, objectType);
                }
            }
            return null;
        }
        final List<ObjectView.FieldInfo> componentFieldInfoList = new ArrayList<ObjectView.FieldInfo>();
        final Map<String, ObjectView.FieldInfo> componentFieldInfoMap = new HashMap<String, ObjectView.FieldInfo>();
        final Form newForm
            = makeForm(repository, namePath, value, fieldInfo.type, null, null,
                       componentFieldInfoList, componentFieldInfoMap, fieldInfoMap, null, formClickListener,
                       inModelMethod, modelOnly, !fieldInfo.isEditable, isInnerForm, isInnerTable);
        fieldInfo.fieldInfoList = componentFieldInfoList;
        fieldInfo.fieldInfoMap = componentFieldInfoMap;
        fieldInfo.formFieldInfoMap = formFieldInfoMap;
        fieldInfo.valueObject = value;
        return newForm;
    }

    public static HttpServletRequest getRequest() {
        return ((VaadinServletRequest)VaadinService.getCurrentRequest()).getHttpServletRequest();
    }

    public static HttpServletResponse getResponse() {
        return ((VaadinServletResponse)VaadinService.getCurrentResponse()).getHttpServletResponse();
    }

}
