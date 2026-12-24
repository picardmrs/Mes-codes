#include <iostream>

#ifndef __MATRIX__
#define __MATRIX__

class Matrix{
private:
    int m;
    int n;
    double* tab;
public:
    Matrix();
    Matrix(int m, int n);
    Matrix(int m, int n, const double* t);
    Matrix(const Matrix& src);
    Matrix(Matrix&& src);
    ~Matrix();
    Matrix& operator=(const Matrix& src);
    Matrix& operator=(Matrix&& src);
    int getM() const { return m; }
    int getN() const { return n; }
    double* operator[](int i);
    double& operator()(int i, int j);
    const double& operator()(int i, int j) const;
    Matrix operator-() const;
    bool isSquare() const;
    Matrix transpose() const;
    friend std::ostream& operator<<(std::ostream& os, const Matrix& a);
    friend std::istream& operator>>(std::istream& is, Matrix& a);
};

Matrix operator+(const Matrix& a, const Matrix& b);
Matrix operator-(const Matrix& a, const Matrix& b);
Matrix operator*(const Matrix& a, const Matrix& b);
Matrix identity(int n);

#endif
