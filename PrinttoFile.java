// PrinttoFile.java - print the displayed graph to a file
//
// Copyright (c) Simon Walton 1997

package sunpos;

import sunpos.*;
import java.io.*;
import java.awt.*;
import java.util.*;

public abstract class PrinttoFile
{

static public void print (SunPlot sp)
{
String fn;
FileOutputStream dest;
double x;

FileDialog fd = new FileDialog (sp, "Select Filename", FileDialog.SAVE);
fd.setDirectory (System.getProperty ("user.dir"));
fd.setFile ("sungraph.ps");
fd.pack();
fd.show();
if (fd.getFile() == null || fd.getFile().length() == 0) return;
fn = fd.getDirectory() + fd.getFile();

try {dest = new FileOutputStream (fn.trim());}
catch (IOException ex){ System.err.println (""+ex);return;}
PrintStream ps = new PrintStream (dest);

ps.println ("%!PS-Adobe-3.0");
ps.println ("%%Title: Sun position for " + sp.name);
ps.println ("%%Creator: SunPos (The Java Sun Position Calculator)");
Date d = new Date();
ps.println ("%%CreationDate: " + d.toLocaleString());
ps.println ("%%Orientation: Portrait");
ps.println ("%%BoundingBox: 124 372 468 590");
ps.println ("%%Pages: 1\n%%EndComments\n%%EndProlog\n%%Page: 1 1");
ps.println ("\n20 dict begin save\n" +
    "% Change the three numbers below to alter the plotting colour\n" +
    "/pathcolour { .88 .18 .15 } def\n" +
    "% Set `true' below to `false' if you don't want the title\n" +
    "/printtitle true def\n\n" +
// draw box
    "/mt {moveto} def /l {lineto} def\n146 397 translate\n" +
    "/csh {dup stringwidth pop neg 2 div 0 rmoveto show} bind def\n" +
    "/c {curveto} def\n" +
    "1.6198 1.6198 scale\nnewpath 0 0 mt 0 15 l 192 15 " +
    "l\n192 0 l closepath 0.9 setgray fill 0 setgray .4 setlinewidth\n" +
    "0 0 mt 0 105 l 192 105 l 192 0 l closepath stroke\n" +
    "/Helvetica findfont 4.5 scalefont setfont [1 .5] 0 setdash " +
    ".2 setlinewidth\n" +
// draw horizontal grid lines
    "\n0 15 106 \n" +
    "    {\n"+
    "    /i exch def \n    0 i mt 192 0 rlineto stroke\n" +
    "    -2 i 1.5 sub mt i 15 sub (   ) cvs dup stringwidth\n" +
    "    pop neg 0 rmoveto show (\\312) show\n" +
    "    } for\n");
// draw vertical grid lines
ps.print ("/Helvetica findfont ");
if (sp.H2 - sp.H1 > 18) ps.print ("[.7 0 0 1 0 0] makefont ");
ps.println ("4 scalefont setfont");
ps.println ("/h " + sp.H1 + " def\n0 " + 192.0 / (sp.H2 - sp.H1) +
    " 193\n    {\n    /x exch def\n" +
    "    x 0 mt 0 105 rlineto stroke\n" +
    "    x -5 mt\n" +
    "    h 12 eq {(Noon) csh" +
    "} {h 12 add 12 mod (  ) cvs\n" +
    "    dup stringwidth pop neg 0 rmoveto show (:00) show} ifelse\n" +
    "    /h h 1 add def\n    } for\n");

// horizon line
ps.println ("[.5] 0 setdash 0 9 mt 192 9 l stroke\n" +
    "[] 0 setdash 0 15 mt 192 15 l stroke\n");

// bearings
int i;
for (i = sp.H1; i <= sp.H2; i++)
    {
    long brg;
    brg = Math.round (sp.sun_azimuth (i, sp.sun_elev (i)) - sp.b_off);
    ps.println (pointx (i, sp) + " -9 mt (" + (brg%360) +
	"\\312) csh");
    }

ps.println ("183 -13.5 mt (Bearing) show\n"
    + "-8.5 57 mt gsave 90 rotate (Elevation) csh grestore\n");

// title
ps.println ("printtitle {/Helvetica-Bold findfont 7 scalefont setfont");
ps.println ("96 112 mt " + toPSstring (sp.name) + " csh}\nif");

// Sun path
ps.println ("\nnewpath 0 0 mt 0 105 l 192 105 l 192 0 l closepath\n" +
    "clip newpath pathcolour setrgbcolor");
ps.println ("0 " + (sp.sun_height (sp.H1) + 15) + " mt .4 setlinewidth");
for (i = sp.H1; i < sp.H2; i++)
    {
    for (x = i + .3333; x <= i+ 1; x += .3333)
	ps.print (pointx (x, sp) + " " + (sp.sun_height (x)+15) + " ");
    ps.println ("c");
    }
ps.println ("stroke");

// Sun logo
ps.println ("\n164 rand 4.66e-9 mul add 85 rand 4.66e-9 mul add\n" +
    "translate 0 0 4 0 360 arc closepath gsave 1 setgray fill\n" +
    "grestore 0 setgray .2 setlinewidth stroke");
ps.println (".028 dup scale -6575 -2650 translate 7 setlinewidth\n" +
    "6642 2310 mt 6634 2438 6687 2513 6822 2445 c stroke\n" +
    "6852 2528 mt 6747 2580 6702 2730 6882 2910 c stroke\n" +
    "6784 2910 mt 6672 2798 6537 2798 6469 2985 c stroke\n" +
    "6349 3030 mt 6454 2745 6409 2640 6222 2618 c stroke\n" +
    "6207 2498 mt 6424 2580 6559 2453 6537 2318 c stroke\n");

ps.println ("restore end\nshowpage");
ps.close();
}

static double pointx (double x, SunPlot sp)
{
double px = (x - sp.H1) / (sp.H2 - sp.H1) * 192;
return Math.round (100 * px) / 100.0;
}

static String toPSstring (String s)
{
StringBuffer ns = new StringBuffer ("(");
int i;

s = s.replace ('\u00B0', '\312'); 	// Latin-1 to PS encoding
s = s.replace ('-', '\261'); 	// hyphen to minus sign
for (i = 0; i < s.length(); i++)
    {
    char c;
    c = s.charAt (i);
    if (c < ' ' || c > '~' || c == '\\' || c == '(' || c == ')')
	ns.append ("\\" + c / 64 + (c/8) % 8 + c % 8);
    else ns.append (c);
    }
ns.append (')');
return ns.toString();
}

}

