// MagDec.java - module to calculate magnetic declination

package sunpos;
import sunpos.*;
import java.io.*;

public abstract class MagDec
{

static final double SCALE = 430;

static final private short[] md_samples =
    {
    19658,    19578,    16507,     -803,   -26804,   -32000, 
   -31575,   -29211,   -25748,   -21515,   -16850,   -12266, 
    -8329,    -5235,    -2495,      698,     4649,     8864, 
    12536,    15138,    16648,    17482,    18175,    18964, 
    10836,     9837,     7410,     3103,    -3463,   -11905, 
   -18844,   -21755,   -21470,   -19025,   -15269,   -11693, 
    -9638,    -8611,    -7285,    -4360,      501,     5770, 
     9435,    10940,    11070,    10904,    10947,    11035, 
     7067,     6323,     4743,     2636,      308,    -3090, 
    -8162,   -12353,   -13909,   -12713,    -9837,    -8807, 
   -10245,   -10916,   -10410,    -8102,    -3261,     2475, 
     6107,     7171,     7233,     7320,     7389,     7277, 
     5019,     4586,     3416,     1977,      923,     -322, 
    -2887,    -5262,    -5870,    -4179,    -2400,    -3668, 
    -6721,    -9144,   -10326,    -9180,    -5368,     -165, 
     3578,     4823,     5021,     5171,     5128,     4977, 
     4170,     3730,     2485,     1141,      480,      109, 
    -1035,    -2023,    -1891,     -433,      166,     -979, 
    -2946,    -5674,    -8323,    -8718,    -6133,    -1733, 
     2131,     3822,     4068,     4047,     3932,     3910, 
     3850,     2742,     1027,     -285,     -530,     -219, 
     -423,     -681,     -350,      674,      837,       76, 
    -1195,    -3522,    -6257,    -7706,    -6479,    -2892, 
     1089,     3531,     4318,     4359,     4089,     3943, 
     3186,     1025,    -1157,    -2323,    -1924,     -665, 
      141,      468,      817,     1339,     1265,      612, 
     -596,    -2732,    -5212,    -7098,    -7078,    -4199, 
      332,     3893,     5531,     5844,     5347,     4497, 
     2327,     -762,    -3396,    -4571,    -3595,    -1083, 
     1232,     2527,     2958,     2773,     2044,      912, 
     -788,    -3205,    -5849,    -8041,    -8695,    -6210, 
     -614,     4624,     7296,     7885,     6998,     5044, 
     2122,    -1804,    -5094,    -6699,    -5448,    -1139, 
     3780,     6581,     6986,     5768,     3661,     1089, 
    -1885,    -5237,    -8660,   -11589,   -13063,   -11158, 
    -3569,     5791,    10310,    10772,     8994,     5914
    };

static private double md (int x, int y)
{
return (md_samples [((x+24) % 24) + 24 * y] / SCALE);
}

public static double calc_magdec (double lat, double lng)
{
double sx, sy, frac_x, frac_y, lx, ux = 0, md;
int x, y;

if (Math.abs (lat) > 60) throw new IllegalArgumentException();

if (lng < -180) lng += 360;
else if (lng >= 180) lng -= 360;
sx = lng/15 + 12; x = (int) sx; frac_x = sx % 1.0;
sy = lat/15 + 4; y = (int) sy; frac_y = sy % 1.0;
lx = interpolate (y, x, frac_x);
if (y != 8) ux = interpolate (y+1, x, frac_x);
md = (1-frac_y) * lx + frac_y * ux;
// System.err.println ("x = " + x+", y = "+y+", frac_x = "+frac_x+", frac_y = " 
// +frac_y+", ux = "+ux+", lx = "+lx+", md = " + md);
return md;
}

// Quadratically interpolate in E<->W direction
static private double interpolate (int y, int x, double f)
{
double m1, m2, m3, Dm, D2m;

if (f < 0.5) {x -= 1; f += 1;}

m1 = md (x, y); m2 = md (x+1, y); m3 = md (x+2, y);
Dm = m2 - m1; D2m = m3 + m1 - 2 * m2;

// System.err.println ("x = "+x+", y = "+y+", f = "+f+",\n    m1 = "+
//     m1+", m2 = "+m2+", m3 = "+m3);

return (m1 + f * (Dm + 0.5 * (f-1) * D2m));
}

}
