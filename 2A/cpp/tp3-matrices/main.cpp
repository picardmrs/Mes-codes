#include <sstream>
#include <utility>
#include "Matrix.h"

int main()
{
    double t[] = {1, 2, 3, 4, 5, 6};
    Matrix vide;
    Matrix a(2, 3, t);
    Matrix b(3, 2, t);
    Matrix z(2, 2);
    std::cout << vide << std::endl;
    std::cout << a << std::endl;
    std::cout << b << std::endl;
    std::cout << z << std::endl;

    Matrix c(a);
    Matrix d;
    d = b;
    Matrix e(std::move(c));
    Matrix f;
    f = std::move(d);
    std::cout << e << std::endl;
    std::cout << f << std::endl;

    a[1][2] = 10;
    a(0, 0) = -1;
    std::cout << a[1][2] << " " << a(0, 0) << std::endl;

    std::cout << a + e << std::endl;
    std::cout << a - e << std::endl;
    std::cout << -a << std::endl;
    std::cout << a*b << std::endl;
    std::cout << b*a << std::endl;
    std::cout << a.transpose() << std::endl;
    std::cout << identity(3) << std::endl;
    std::cout << a.isSquare() << " " << (a*b).isSquare() << std::endl;

    std::istringstream iss("2 2 1 2 3 4");
    Matrix g;
    iss >> g;
    std::cout << g << std::endl;
}
