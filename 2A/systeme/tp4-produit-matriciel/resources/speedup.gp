# Real time of the product as a function of the number of threads.
# times.txt: lines "RESULT size threads real_1 real_n" (see the lab sheet).
set title "Matrix product (Unix lab)"
set xlabel "number of threads"
set ylabel "real time (s)"
set grid
set key top right
plot "times.txt" using 3:5 with linespoints title "several threads", \
     "times.txt" using 3:4 with lines dashtype 2 title "one thread"
pause mouse close
