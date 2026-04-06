// SunPos - java-based Sun position calculator
//
// Copyright (c) 1997 Simon Walton

package sunpos;
import sunpos.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.applet.*;
import java.net.*;


public class SunPos extends Frame
{
TextField dayText, latText, longText, riseText, setText, tzText;

Label statusLabel; Color defaultColor;

Choice mnthChoice, yearChoice, cityChoice;
int defaultCity;

Button setriseButton, plotButton, helpButton, clearButton, quitButton,
    mapButton;

GridBagLayout gridbag = new GridBagLayout();

static final String months[] =
    {"January", "February", "March", "April", "May", "June", "July", 
    "August", "September", "October", "November", "December"};
static final String days[] =
    {"Sun", "Mon", "Tues", "Wednes", "Thurs", "Fri", "Satur"};


static final City cityList[] = 
    {
    new City ("Beijing", "39.4", "-116.2", 8, -5.8),
    new City ("Bombay", "19.0", "-72.9", 5.5, -0.9),
    new City ("Budapest", "47.5", "-19.1", 1, 3.1),
    new City ("Buenos Aires", "-34.6", "58.4", -3, -6.7),
    new City ("Cape Town", "-33.9", "-18.5", 2, -23.6),
    new City ("Chicago", "41.8", "87.6", -6, -2.9),
    new City ("Dallas", "32.8", "96.8", -6, 5.1),
    new City ("Dublin", "53.4", "6.25", 0, -5.7),
    new City ("Hong Kong", "22.2", "-114.17", 8, -2.0),
    new City ("Jerusalem", "31.8", "-35.2", 2, 3.4),
    new City ("Lagos", "6.2", "-3.8", 1, -3.6),
    new City ("London", "51.5", "0.1", 0, -2.7),
    new City ("Los Angeles", "34.1", "118.3", -8, 13.6),
    new City ("Cities", "", "", 100, 100),
    new City ("Madrid", "40.4", "3.7", 1, -2.6),
    new City ("Melbourne", "-37.8", "-145.0", 10, 11.6),
    new City ("Miami", "25.8", "80.2", -5, -5.4),
    new City ("Montr\u00E9al", "45.5", "73.6", -5, -15.6),
    new City ("Moscow", "55.8", "-37.3", 3, 9.3),
    new City ("Nairobi", "-1.2", "-36.9", 3, 0.1),
    new City ("New York", "40.8", "74.0", -5, -13.5),
    new City ("Paris", "48.9", "-2.3", 1, -1.5),
    new City ("Rio de Janeiro", "-23.0", "43.2", -3, -21.5),
    new City ("Rome", "41.9", "-12.5", 1, 1.5),
    new City ("Tehran", "35.7", "-51.42", 3.5, 3.8),
    new City ("Tokyo", "35.8", "-139.5", 9, -7.0),
    new City ("Vancouver", "49.25", "123.1", -8, 19.2),
    new City ("Wellington", "-41.3", "-174.8", 12, 22.0)
    };

double lat, lng, tz;
SetRiseCalc  curCalc = null;
String dayname;
Frame helpDialog = null;
final boolean isApplet = false;

public SunPos (String title, int year)
{
super (title);
int i;
Label l;

dayText = new TextField (2); dayText.setEditable (true);
latText = new TextField (7); latText.setEditable (true);
longText = new TextField (7); longText.setEditable (true);
riseText = new TextField (8); riseText.setEditable (false);
setText = new TextField (8); setText.setEditable (false);
tzText = new TextField (4); tzText.setEditable (false);
dayText.requestFocus();
statusLabel = new Label ("", Label.CENTER);
defaultColor = statusLabel.getBackground();
statusLabel.setFont (new Font ("Helvetica", Font.PLAIN, 14));

mnthChoice = new Choice();
for (i = 0; i < 12; i++) 
    mnthChoice.addItem (months [i].substring (0, 3));
java.util.Date d = new java.util.Date();
mnthChoice.select (d.getMonth());

yearChoice = new Choice();
if (isApplet) year = d.getYear() + 1900;
for (i = 0; i < 4; i++) yearChoice.addItem( (year + i) + "");
cityChoice = new Choice();
for (i = 0; i < cityList.length; i++)
    {
    cityChoice.addItem (cityList [i].name);
    if (cityList [i].tz == 100) 
        cityChoice.select (defaultCity = i);
    }

setriseButton = new Button ("Sunrise/set");
plotButton = new Button ("Plot Sun path");
helpButton = new Button ("Help");
clearButton = new Button ("Clear");
quitButton = new Button ("Quit");
// mapButton = new Button ("Show map");

this.setLayout (gridbag);

constrain (this, new Label ("Select date"), 0, 0, 3, 1);
constrain (this, new Label ("Select city"), 3, 0, 1, 1);
constrain (this, new Label ("or enter coordinates"), 4, 0, 3, 1);
constrain (this, new Label ("Click here"), 7, 0, 1, 1);

constrain (this, dayText, 0, 1, 1, 1);
constrain (this, mnthChoice, 1, 1, 1, 1);
constrain (this, yearChoice, 2, 1, 1, 1);
constrain (this, cityChoice, 3, 1, 1, 1);
constrain (this, new Label ("lat.", Label.RIGHT), 4, 1, 1, 1,
    GridBagConstraints.NONE, GridBagConstraints.EAST, 0.0, 0.0,
    0, 0, 0, 0);
constrain (this, latText, 5, 1, 1, 1);
constrain (this, new Label ("North", Label.LEFT), 6, 1, 1, 1);
constrain (this, setriseButton, 7, 1, 1, 1);
constrain (this, new Label ("Rise:", Label.RIGHT), 8, 1, 1, 1);
constrain (this, riseText, 9, 1, 1, 1,
    GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER,
    1.0, 0.0, 0, 0, 0, 0);
constrain (this, new Label ("GMT", Label.RIGHT), 10, 1, 1, 1);
constrain (this, tzText, 11, 1, 1, 1);
constrain (this, plotButton, 12, 1, 2, 1, 0, 4, 0, 4);

// constrain (this, mapButton, 3, 2, 1, 1);
constrain (this, new Label ("long.", Label.RIGHT), 4, 2, 1, 1);
constrain (this, longText, 5, 2, 1, 1);
constrain (this, new Label ("West", Label.LEFT), 6, 2, 1, 1);
constrain (this, new Label ("Set:", Label.RIGHT), 8, 2, 1, 1);
constrain (this, setText, 9, 2, 1, 1,
    GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER,
    1.0, 0.0, 0, 0, 0, 0);
constrain (this, helpButton, 11, 2, 1, 1);
constrain (this, clearButton, 12, 2, 1, 1);
if (!isApplet) constrain (this, quitButton, 13, 2, 1, 1);

constrain (this, statusLabel, 0, 3, 14, 1, GridBagConstraints.HORIZONTAL,
    GridBagConstraints.CENTER, 1.0, 1.0, 0, 0, 0, 0);
constrain (this, l = new Label ("The Java\u00AE Sun Position Calculator",
    Label.CENTER),
    0, 4, 14, 1, GridBagConstraints.HORIZONTAL,
    GridBagConstraints.CENTER, 1.0, 1.0, 0, 0, 0, 0);
l.setFont (new Font ("Helvetica", Font.BOLD, 14));
l.setBackground (new Color (71, 156, 193));

this.pack();
}

// The main constrain method
public static void constrain (Container container, Component component,
   int grid_x, int grid_y, int grid_width, int grid_height, int fill,
   int anchor, double weight_x, double weight_y, int top, int left,
   int bottom, int right)
{
GridBagConstraints c = new GridBagConstraints();
c.gridx = grid_x; c.gridy = grid_y;
c.gridwidth = grid_width; c.gridheight = grid_height;
c.fill = fill; c.anchor = anchor;
c.weightx = weight_x; c.weighty = weight_y;
if (top + bottom + left + right > 0)
    c.insets = new Insets(top, left, bottom, right);

((GridBagLayout) container.getLayout()).setConstraints (component, c);
container.add (component);
}

// This version of constrain() positions a component that
//   does not grow, but does have margins
public static void constrain (Container container, Component component,
    int grid_x, int grid_y, int grid_width, int grid_height, int top,
    int left, int bottom, int right)
{
constrain (container, component, grid_x, grid_y, grid_width, grid_height,
    GridBagConstraints.NONE, GridBagConstraints.CENTER, 0.0, 0.0, top,
    left, bottom, right);
}

// This version of constrain() positions a component that
//   does not grow and does not have margins
public static void constrain (Container container, Component component,
    int grid_x, int grid_y, int grid_width, int grid_height)
{
constrain (container, component, grid_x, grid_y, grid_width, grid_height,
    GridBagConstraints.NONE, GridBagConstraints.CENTER, 0.0, 0.0,
    0, 0, 0, 0);
}

public static void main (String argv[])
{
int yr = 0;

if (argv.length > 1)
    {
    System.err.println ("usage: java SunPos [year]");
    System.exit (1);
    }

if (argv.length == 1) 
    {
    try {yr = Integer.parseInt (argv [0]);}
    catch (NumberFormatException ex)
        {
        System.err.println ("usage: java SunPos [year]");
        System.exit (1);
        }
    }
else 
    {
    java.util.Date d = new java.util.Date();
    yr = d.getYear() + 1900;
    }
Frame f = new SunPos ("Sun Position Calculator", yr);
f.show();
}

public String getAppletInfo()
{
return "The Java Sun Position Calculator v1.1. By Simon Walton";
}

public boolean handleEvent (Event e)
{   
boolean done = false;

switch (e.id)
{
case Event.ACTION_EVENT:
    if (e.target == quitButton) System.exit (0);

    if (e.target == cityChoice)
        {
        int i;
        i = cityChoice.getSelectedIndex();
        latText.setText (cityList [i].lat); longText.setText (cityList [i].lng);
        }
    else if (e.target == setriseButton)
        {
        try {calc_setrise();}
        catch (IllegalArgumentException ex)
            {
            ohshit ("Bad value entered!");
            }
        done = true;
        }
    else if (e.target == clearButton)
        {
        clear();
        done = true;
        }
    else if (e.target == plotButton)
        {
        do_plot();
        done = true;
        }
    else if (e.target == helpButton)
        {
        if (helpDialog == null) openHelp(); else closeHelp();
        done = true;
        }
    else if (e.target == mapButton)
	{
	popupMap(); done= true;
	}
    break;

case Event.KEY_RELEASE:
    if (e.key == '\r' || e.key == '\n' || e.key == '\t')
        {   
        done = true;
        if (e.target == dayText) latText.requestFocus();
        else if (e.target == latText) longText.requestFocus();
        else if (e.target == longText) dayText.requestFocus();
        else if (e.target == tzText) do_tz();
        else done = false;
        }
    else if (e.key == 'q' || e.key == 'Q')
	{
	done = true;
	if (!isApplet) System.exit (0);
	}
    else if (e.key == 'c' || e.key == 'C')
	{
	done = true;
	clear();
	}
    break;

} // close switch

if (done) return (true); else return super.handleEvent (e);
}

void calc_setrise()
{
int uday, b;

int d = Integer.parseInt (dayText.getText().trim());
if (d <= 0 || d > 31) throw new IllegalArgumentException();
int m = mnthChoice.getSelectedIndex() + 1;
int y = Integer.parseInt (yearChoice.getSelectedItem());

lat = Double.valueOf (latText.getText().trim()).doubleValue();
if (lat > 90 || lat < -90) throw new
    IllegalArgumentException();
lng = Double.valueOf (longText.getText().trim()).doubleValue();
if (lng > 190 || lng < -190) throw new
    IllegalArgumentException();

dayname = months [m-1] + " " + d + ", " + y + " (" + lat + "\u00B0 N, "
    + lng + "\u00B0 W)";

// Calculate days since Unix epoch, ie. since start of 1970

if (m <= 2) {m += 12; y--;}
if (303*y + 32*m + d < 479681) b = -2; else b = y/400 - y/100;
uday = (int) (365.25 * y) + (int) (30.6 * ++m) + d + b - 719591;

int dow = (uday + 4) % 7;
if (dow < 0) dow += 7;
dayname = days [dow] + "day, " + dayname;

SetRiseCalc c = null;
try {curCalc = c = new SetRiseCalc (uday, lat, lng);}
catch (PolarDayException ex)
    {
    ohshit ("This day has no sunrise!");
    riseText.setText ("--------");
    setText.setText ("--------");
    curCalc = c = ex.src;
    }

tz = cityList [cityChoice.getSelectedIndex()].tz;
if (tz == 100)
    {
    tz = Math.floor ((7.5 - lng) / 15);  // theoretical TZ
    if (tz == -1) tz = 0;                // fudge factors
    if (tz == 0 && lat > 36 && lat < 50) tz = 1;
    else if (tz == 11) tz = 12;
    else if (tz == 9 && lat < -10) tz = 9.5;
    }

if (lat > 24 && m > 3 && m < 11) tz += 1;  // DST
if (lat < -24 && (m < 3 || m > 10)) tz += 1;    // DST

if (!c.ispolar)
    {
    print_time (riseText, c.risetime + tz);
    print_time (setText, c.settime + tz);
    resetStatus();
    }
tzText.setText (tz >= 0 ? "+" + tz + " " : tz + " ");
tzText.setEditable (true);
}

private void print_time (TextField tf, double t)
{
int h, m, s;

t = (t + 24) % 24;
h = (int) t;
m = (int) ((t-h) * 60);
s = (int) (t * 3600) % 60;
tf.setText (h + ":" + m + ":" + s);
}

private void do_tz()
{
SetRiseCalc c = curCalc;

try {tz = Double.valueOf (tzText.getText()).doubleValue();}
catch (NumberFormatException ex) {return;}
if (!c.ispolar)
    {
    print_time (riseText, c.risetime + tz);
    print_time (setText, c.settime + tz);
    }
resetStatus();
}

private void do_plot()
{
if (curCalc == null)
    {
    try {calc_setrise();}
    catch (IllegalArgumentException ex)
        {return;}
    if (curCalc == null) return;
    }

this.setCursor (WAIT_CURSOR);
do_tz();
double md = cityList [cityChoice.getSelectedIndex()].mdec;
new SunPlot (curCalc, tz, dayname, md);
this.setCursor (DEFAULT_CURSOR);
}

private void resetStatus()
{
statusLabel.setText ("");
statusLabel.setBackground (defaultColor);
}

private void ohshit (String s)
{
Color wc = Color.red;

statusLabel.setText (s);
statusLabel.setBackground (wc);
}

private void clear ()
{
riseText.setText (""); setText.setText ("");
tzText.setText (""); tzText.setEditable (false);
dayText.setText (""); latText.setText ("");
longText.setText (""); 
resetStatus();
cityChoice.select (defaultCity);
dayText.requestFocus();
curCalc = null;
}

// static final String MAPURL = "http://www.cs.ucla.edu/~simonw/sunpos/map.gif";
static final String MAPURL = "file:///home/simonw/java/sunpos/map.gif";

void popupMap()
{
Image mi;
Frame mf = new Frame ("SunPos World Map");
Applet apt = new Applet ();
try {mi = apt.getImage (new URL(MAPURL));}
catch (MalformedURLException ex){
System.err.println ("Bad URL" + ex); return;}
MapCanvas mc = new MapCanvas (this, mi);
mf.add (mc);
mf.setCursor (CROSSHAIR_CURSOR);
mf.pack ();
mf.show ();
}

void openHelp()
{
String helptext =
    " To use the Java Sun position calculator enter the date that\n" +
    " you wish to find the Sun position for, then the desired location.\n" +
    " You may either choose the location from the built-in list of\n" +
    " cities, or enter the latitude and longitude directly.  When\n" +
    " entering coordinates directly use negative values for latitudes\n" +
    " south of the Equator and longitudes east of the Greenwich\n" +
    " meridian.  Then click on the Sunrise/set button to display the\n" +
    " relevant times for this date and place.  The calculator will\n" +
    " attempt to display the results in local time.  It will do this\n" +
    " by taking a wild guess at the location's timezone, and display\n" +
    " this as an offset from Greenwich Mean Time.  If the timezone is\n" +
    " incorrect change it to the correct value (and hit return).  To\n" +
    " plot a graph of the Sun's position over the course of that day\n" +
    " click on the Plot Sun path button.   The displayed graph\n" +
    " gives the Sun's position in terms of elevation (degrees above\n" +
    " the horizon) and compass bearing (azimuth).  To read a point\n" + 
    " on the graph accurately click on it with the crosshairs cursor.\n";

TextArea text = new TextArea (helptext, 20, 62);
helpDialog = new Frame ("Help for Sun Calc");

text.setEditable (false);
text.setFont (new Font ("TimesRoman", Font.PLAIN, 14));
text.setBackground (new Color (71, 156, 193));
helpDialog.setLayout(new FlowLayout());
helpDialog.add (text);
helpDialog.pack();
helpDialog.show();
}

void closeHelp()
{   
helpDialog.dispose ();
helpDialog = null;
}   

}

class City 
{
String name, lat, lng;
double tz;
double mdec;
 
public City (String n, String lt, String lg, double t, double md)
{
name = n; lat = lt; lng = lg; tz = t; mdec = md;
}

}

class SetRiseCalc
{
public double lmt, lat, lng;
public double settime = 24, risetime = 0;
public static final int RISE = 0, SET = 1;
public double risedec, setdec, riseE, setE;
public boolean ispolar = false;

static double radian (double x) {return (x * Math.PI / 180);}
static double degree (double x) {return (x * 180 / Math.PI);}

/* constructor for polar days */
SetRiseCalc(double dec, double E, double lat, double lng)
{
risedec = setdec = dec;
riseE = setE = E;
this.lng = lng; this.lat = lat;
risetime = .5 - Math.floor ((7.5 - lng) / 15);
settime = risetime + 23;
ispolar = true;
}

SetRiseCalc (int day, double lat, double lng) throws
    PolarDayException
{
lmt = -lng/15;  // offset from GMT
this.lat = lat; this.lng = lng;
risetime = find_time (day, RISE);
settime = find_time (day, SET);
}

static final double sin_eps = 0.397781461;

private double find_time (int d, int op) throws PolarDayException
{
double T1, L, G, lam, E, dec, x;
double UT, T2, a, b, fg, t;
double sin_h = -0.014543898; //Math.sin (radian (-50/60));
double tau, sinG;

fg = op == RISE ? 6 : 18;
UT = fg - lmt;
T1 = (d - 10957.5 + UT/24) / 36525; // Centuries since J2000
L = (280.460 + 36000.76982 * T1) % 360;
G = (357.5227 + 35999.05030 * T1) % 360;
lam = L + (a = 1.9146 * Math.sin (radian (G)) +
    0.020 * Math.sin (radian(2*G)));
E = 2.4658 * Math.sin (radian(2*lam)) - 0.0531 * Math.sin (radian(4*lam)) - a;

b = sin_eps * Math.sin (radian(lam));
dec = Math.asin (b);
x = (sin_h - Math.sin (radian(lat)) * b) / (Math.cos(radian(lat)) * Math.cos (dec));
if (x > 1.0) t = 0;
else if (x < -1.0) t = 180;
else t = degree (Math.acos(x));

if (op == RISE) t = -t;
tau = 15 * UT - 180 + E - lng;
tau = (tau + 900) % 360 - 180;
UT += (t - tau)/15;

// Second iteration...
T2 = (d - 10957.5 + UT/24) / 36525;
L = (280.460 + (0.000304*T2 + 36000.76982) * T2) % 360;
G = (357.5227 + (-0.000156*T2 + 35999.05030) * T2) % 360;

sinG = Math.sin (radian (G));
lam = L + (a = 1.9146 * sinG +
    0.020 * Math.sin (radian(2*G)) + 0.0003 * Math.sin (radian(3*G)));
E = 2.4658 * Math.sin (radian(2*lam)) - 0.0531 * Math.sin (radian(4*lam)) - a;

b = sin_eps * Math.sin (radian(lam));
dec = Math.asin (b);
x = (sin_h - Math.sin (radian(lat)) * b) / (Math.cos(radian(lat)) * Math.cos (dec));

if (x > 1.0 || x < -1.0) 
    throw new PolarDayException (new
	SetRiseCalc (dec, E, lat, lng), x > 1 ? PolarDayException.DAYLIGHT
	: PolarDayException.DARKNESS);
else t = degree (Math.acos(x));

if (op == RISE) t = -t;
tau = 15 * UT - 180 + E - lng;
tau = (tau + 900) % 360 - 180;
UT += (t - tau)/15;

if (op == RISE) {risedec = dec; riseE = E;}
else {setdec = dec; setE = E;}

return (UT);
}

}

class PolarDayException extends Exception
{

final static int UNKNOWN = 0;
final static int DAYLIGHT = 1;
final static int DARKNESS = 2;

public int arg = UNKNOWN;
public SetRiseCalc src = null;

public PolarDayException (int x) {arg = x;}
public PolarDayException (SetRiseCalc s, int x)
{src = s; arg = x;}
}

class SunPlot extends Frame
{
TextField tmText, azText, heightText;
Button dismissButton, printButton;
Choice bearingChoice;
GraphCanvas graph;
SetRiseCalc src;
String name;
double tz;
int bc;

public SunPlot (SetRiseCalc c, double tz, String name,
    double md)
{
super ("Sun Position");

GridBagLayout gb = new GridBagLayout();

tmText = new TextField (5);
tmText.setEditable (false);
azText = new TextField (4);
azText.setEditable (false);
heightText = new TextField (4);
heightText.setEditable (false);
dismissButton = new Button ("Dismiss");
printButton = new Button ("Print to file (PostScript)");
bearingChoice = new Choice();
bearingChoice.addItem ("True North");
bearingChoice.addItem ("Magnetic North");
bearingChoice.select (bc = 0);
graph = new GraphCanvas(this);
graph.setBackground (Color.white);
graph.resize (600, 400);

this.setLayout (gb);

Label lb;
SunPos.constrain (this, lb = 
    new Label("Sun Position for "+name, Label.CENTER), 0, 0, 6, 1,
    GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER,
    0.0, 0.0, 1, 1, 1, 1);
lb.setFont (new Font ("Helvetica", Font.BOLD, 12));
SunPos.constrain (this, graph, 0, 1, 6, 1,
    GridBagConstraints.BOTH, GridBagConstraints.CENTER,
    1.0, 1.0, 0, 0, 5, 0);
SunPos.constrain (this, new Label ("Time:", Label.RIGHT), 0, 2, 1, 1,
    GridBagConstraints.NONE, GridBagConstraints.EAST, 0.0, 0.0,
    0, 0, 0, 0);
SunPos.constrain (this, tmText, 1, 2, 1, 1,
    GridBagConstraints.NONE, GridBagConstraints.CENTER, 1.0, 1.0,
    0, 0, 0, 0);
SunPos.constrain (this, new Label ("Bearing:", Label.RIGHT), 2, 2, 1, 1,
    GridBagConstraints.NONE, GridBagConstraints.EAST, 0.0, 0.0,
    0, 0, 0, 0);
SunPos.constrain (this, azText, 3, 2, 1, 1,
    GridBagConstraints.NONE, GridBagConstraints.CENTER, 1.0, 1.0,
    0, 0, 0, 0);
SunPos.constrain (this, new Label ("Elevation:", Label.RIGHT), 4, 2, 1, 1,
    GridBagConstraints.NONE, GridBagConstraints.EAST, 0.0, 0.0,
    0, 0, 0, 0);
SunPos.constrain (this, heightText, 5, 2, 1, 1, 
    GridBagConstraints.NONE, GridBagConstraints.WEST, 1.0, 1.0,
   0, 0, 0, 0);
SunPos.constrain (this, dismissButton, 0, 3, 2, 1,
    GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER,
    0.1, 1.0, 0, 1, 0, 1);
SunPos.constrain (this, bearingChoice, 2, 3, 2, 1,
    GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER,
    0.1, 1.0, 0, 1, 0, 1);
SunPos.constrain (this, printButton, 4, 3, 2, 1, 
    GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER,
    0.1, 1.0, 0, 1, 0, 1);

src = c;
this.tz = tz;
this.name = name;

if (md == 100) 
    {
    try {mag_dec = MagDec.calc_magdec (c.lat, c.lng);}
    catch (IllegalArgumentException ex){md_isvalid = false;}
    }
else mag_dec = md;
if (md_isvalid)
    {
    b_off = mag_dec - 360; bearingChoice.select (bc = 1);
    }
else b_off = 0;

this.setCursor (CROSSHAIR_CURSOR);
this.pack();
this.show();
}

int H1, H2, llx, lly, h, w;
double k1, k2, k3, sindec, sinlat, coslat, mag_dec, b_off;
boolean md_isvalid = true;

double radian (double x) { return SetRiseCalc.radian (x);}
double degree (double x) { return SetRiseCalc.degree (x);}

void plotSun (Graphics g)
{
double dec, E, x, y;
int i;
SetRiseCalc c = src;
double d;

Dimension sz = graph.size();

h = Math.max (sz.height - 60, 150);
w = Math.max (sz.width - 40, 290);
llx = 20; lly = 20;
sz.height = h + 60; sz.width = w + 40;
dec = (c.risedec + c.setdec) / 2; E = (c.riseE + c.setE) / 2;
sindec = Math.sin (dec);
sinlat = Math.sin (radian (c.lat));
coslat = Math.cos (radian (c.lat));
k1 = sinlat * sindec;
k2 = coslat * Math.cos (dec);
k3 = E - 15 * tz - 180 - c.lng;

H1 = (int) (c.risetime + tz - 0.25);
H2 = (int) (c.settime + tz + 1.25);
g.setColor (new Color (0x78, 0xb6, 0xf8));
g.fillRect (llx, lly, w, pointy (0) - lly); 
g.setColor (new Color (220, 220, 220));
g.fillRect (llx, pointy (0), w, pointy (0) - pointy (15));
g.setColor (Color.black);
g.setFont (new Font("DialogInput", Font.PLAIN, 9));
String hs;
long brg;
for (i = H1; i <= H2; i++)
    {
    hs = i == 12 ? "Noon" : (i+12) % 12 + ":00";
    g.drawLine (pointx (i), pointy (-15), pointx (i), pointy (90));
    g.drawString (hs, pointx (i) - 8, sz.height - 29);
    brg = Math.round (sun_azimuth (i, sun_elev (i)) - b_off);
    g.drawString ((brg % 360) + "\u00B0", pointx (i) - 6, sz.height - 17);
    }
g.drawString ("Bearing", sz.width - 40, sz.height - 6);

for (i = -15; i <= 90; i += 15)
    {
    g.drawLine (pointx (H1), pointy (i), pointx (H2), pointy (i));
    g.drawString (i + "\u00B0", 4, pointy (i) + 2);
    }
g.drawLine (pointx (H1), pointy (0) + 1, pointx (H2), pointy (0) + 1);
g.drawString ("Elevation", 20, 10);
g.clipRect (llx, lly, w, h);
g.setColor (Color.red);

double prev_x = H1; double prev_y = sun_height (prev_x);
for (x = H1 + 0.2; x <= H2; x += 0.2)
    {
    y = sun_height (x);
    g.drawLine (pointx (prev_x), pointy (prev_y), pointx (x), pointy (y));
    prev_x = x; prev_y = y;
    }
d =  Math.min (sz.height * 0.06, sz.width * 0.04);
drawSun (g, sz.width * 0.87, pointy (77.0), d);
System.gc();
}

private int pointx (double x)
{
return (int) ( (x-H1) / (H2-H1) * w + llx + 0.5);
}

private int pointy (double y)
{
return (int) ( (90-y) / 105 * h + lly + 0.5);
}

private void drawSun (Graphics g, double X, double Y, double sz)
{
double x1, y1, x2, y2;
double sc45, t;
int i;

g.setColor (Color.yellow);
g.fillOval ((int)(X - sz/2 + .5), (int)(Y - sz/2 +.5), (int) sz, (int) sz);
g.setColor (Color.black); 
g.drawOval ((int)(X - sz/2 + .5), (int)(Y - sz/2 +.5), (int) sz, (int) sz);

x1 = x2 = 0;
y1 = sz * .7; y2 = sz * 1.2;
sc45 = Math.sqrt (.5);

for (i = 0; i < 8; i++)
    {
    g.drawLine ((int)(X+x1+.5), (int)(Y+y1+.5), (int)(X+x2+.5),
        (int)(Y+y2+.5));
    t = x1*sc45 - y1*sc45;
    y1 = x1*sc45 + y1*sc45; x1 = t;
    t = x2*sc45 - y2*sc45;
    y2 = x2*sc45 + y2*sc45; x2 = t;
    }
}

double sun_elev (double x)
{
return degree (Math.asin (k1 + k2 * Math.cos (radian (15*x + k3))));
}

double sun_height (double x)
{
double se = sun_elev (x);
se += (90-se) * (90-se) * (34/60/8100);	// atmospheric refraction
return (se);
}

double sun_azimuth (double x, double ht)
{
ht = Math.min (89.99, ht);

double sa = degree (Math.acos ((sindec - sinlat * Math.sin (radian (ht))) 
    / (coslat * Math.cos (radian (ht)))));
if (15*x + k3 >= 0) sa = 360 - sa;
return (sa);
}

public double mDrag (int x, int y)
{
double sh, hr, hr2;
String ht;

if ( x < llx || y < lly || x > llx + w || y > lly + h) return -100.0;
sh = 90 - (((double) y - lly) / h * 105.0);
hr = ((double) x - llx) / w * (H2-H1) + H1;
hr2 = (hr + 11.0083) % 12 + 1;
tmText.setText ((int) hr2 + ":" + (int)(hr2*60 % 60));
heightText.setText (Math.round (sh) + "\u00B0");
return hr;
}

public void mDown (int x, int y)
{
azText.setText ("");
mDrag (x, y);
}

public void mUp (int x, int y)
{
double hr = mDrag (x, y);
if (hr < -30) return;
int brg = (int) (sun_azimuth (hr, sun_elev (hr)) - b_off + .5);
brg = brg % 360;
azText.setText (brg + "\u00B0");
System.gc();
}

public boolean handleEvent (Event e)
{  
boolean done = false;

switch (e.id)
{
case Event.ACTION_EVENT:
    if (e.target == dismissButton) 
        {
        dispose();
        done = true;
        }
    else if (e.target == bearingChoice)
        {
        int i;
	if (!md_isvalid) {bearingChoice.select (0); break;}

        i = bearingChoice.getSelectedIndex();
        if (i != bc)
            {
            bc = i;
            b_off = i == 0 ? 0 : mag_dec - 360;
            graph.update (graph.getGraphics());
            }
        }
    else if (e.target == printButton)
	{
	setCursor (this.WAIT_CURSOR);
	PrinttoFile.print (this);
	setCursor (this.CROSSHAIR_CURSOR);
	done = true;
	}
    break;

case Event.KEY_RELEASE:
    if (e.key == 'q' || e.key == 'Q')
        {
        dispose(); 
        done = true;
        }
    else if (e.key == 'm' || e.key == 'M')
	{
	b_off = mag_dec - 360;
	bc = 1;
	graph.update (graph.getGraphics());
	done = true;
	}
    else if (e.key == 't' || e.key == 'T')
	{
	b_off = 0;
	bc = 0;
	graph.update (graph.getGraphics());
	done = true;
	}
    break;

} /* close switch */

if (done) return (true); else return super.handleEvent (e);
}

/* no longer used

// calculate local magnetic declination
// NB: this is very approximate!
private double calc_magdec()
{
double a, b, c, C, md;
double mn_lat, mn_long;

if (src.lat <= 0)
    {
    if (src.lng > 20) {mn_lat = -60; mn_long = -105;}
    else {mn_lat = -66; mn_long = -135;}
    }
else if (src.lng < 50 && src.lng > -70)
    {mn_lat = 80; mn_long = 170;}
else if (src.lng < -70)
    {mn_lat = 75; mn_long = -95;}
else
    {mn_lat = 69; mn_long = 89;}

if (mn_lat == 90 || Math.abs (src.lat) == 90) return 0;  // ??
a = radian (90 - src.lat); b = radian (90 - mn_lat);
C = radian (mn_long - src.lng);

c = Math.acos (Math.cos (a) * Math.cos (b) + Math.sin (a) * Math.sin (b) 
    * Math.cos (C));
md = Math.asin (Math.sin (C) * Math.sin (b) / Math.sin (c));
if (src.lat <= 0) return degree (md);
else return -degree (md);  // subtract from True North bearing for Mag N.
}
*/

}

class GraphCanvas extends Canvas
{
SunPlot sp;

public GraphCanvas (SunPlot s)
{
super();

sp = s;
}

public void paint (Graphics g)
{
sp.plotSun (g);
}

public boolean mouseDrag (Event ev, int x, int y)
{
sp.mDrag (x, y);
return true;
}

public boolean mouseDown (Event ev, int x, int y)
{
sp.mDown (x, y);
return true;
}

public boolean mouseUp (Event ev, int x, int y)
{
sp.mUp (x, y);
return true;
}
}

class MapCanvas extends Canvas
{
Image img; 
int x, y; double lat, lng;
SunPos parent;

public MapCanvas (SunPos p, Image mi)
{
parent = p; img = mi;
}

public void paint (Graphics g)
{
g.drawImage (img, 0, 0, this.getParent());
}

public boolean mouseDrag (Event e, int x, int y)
{

return true;
}

}
