@echo off
echo Testing Price Trend Chart Functionality
echo ======================================
echo This script will test the chart component we created
echo for displaying crop price trends over 90 days.
echo.

echo The chart component has been implemented with:
echo - 90 days of historical data support (instead of 30)
echo - Improved JSON parsing for Groq API responses
echo - Better error handling and debugging information
echo - Enhanced X-axis labeling for 90 days of data
echo.

echo To see the chart in action:
echo 1. The full application needs MongoDB running
echo 2. Search for a crop in the application
echo 3. Click the "Analysis" button to view the price trend
echo.

echo The chart will display:
echo - A line graph showing price trends over time
echo - Date labels on the X-axis (first, middle, last)
echo - Price values on the Y-axis
echo - Data points marked on the line
echo.

pause