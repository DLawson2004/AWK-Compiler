BEGIN {
a = 5
b = 10

printf ("The amount of oranges are: %d\n", b)
printf ("The price of each orange is $%d\n", a)
}

function newStock (w, x, y, z) {
y = y * z
w = w - x/z

printf "\n"
printf "The new stock of oranges is: %d\n", y
printf "The new cost of oranges is $%d\n", w 
printf "\n"
printf "\n"

ty = y
y = y ^ z * x
w = w + ty - w/z

printf "The new stock of oranges in the next 3 years is: %d\n", y
printf "The new cost of oranges in the next 3 year is $%d\n", w 
}

END {
w = 5; x = 4
y = 10; z = 2

newStock(w,x,y,z)
}