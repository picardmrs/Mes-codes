#include <cstring>
#include <utility>
#include "Matrix.h"

Matrix::Matrix() : m(0), n(0), tab(nullptr) {}

Matrix::Matrix(int m, int n) : m(m), n(n), tab(nullptr){
    if(m*n > 0)
        tab = new double[m*n]();
}

Matrix::Matrix(int m, int n, const double* t) : m(m), n(n), tab(nullptr){
    if(m*n > 0){
        tab = new double[m*n];
        std::memcpy(tab, t, m*n*sizeof(double));
    }
}

Matrix::Matrix(const Matrix& src) : m(src.m), n(src.n), tab(nullptr){
    if(m*n > 0){
        tab = new double[m*n];
        std::memcpy(tab, src.tab, m*n*sizeof(double));
    }
}

Matrix::Matrix(Matrix&& src) : m(src.m), n(src.n), tab(src.tab){
    src.m = 0;
    src.n = 0;
    src.tab = nullptr;
    std::cout << "Matrix(Matrix&&) " << this << " <- " << &src << std::endl;
}

Matrix::~Matrix(){
    delete[] tab;
}

Matrix& Matrix::operator=(const Matrix& src){
    Matrix copy(src);
    std::swap(m, copy.m);
    std::swap(n, copy.n);
    std::swap(tab, copy.tab);
    return *this;
}

Matrix& Matrix::operator=(Matrix&& src){
    delete[] tab;
    m = src.m;
    n = src.n;
    tab = src.tab;
    src.m = 0;
    src.n = 0;
    src.tab = nullptr;
    std::cout << "operator=(Matrix&&) " << this << " <- " << &src << std::endl;
    return *this;
}

double* Matrix::operator[](int i){
    if(i < 0 || i >= m)
        throw "ligne hors limites";
    return tab + i*n;
}

double& Matrix::operator()(int i, int j){
    if(i < 0 || i >= m || j < 0 || j >= n)
        throw "indice hors limites";
    return tab[i*n + j];
}

const double& Matrix::operator()(int i, int j) const{
    if(i < 0 || i >= m || j < 0 || j >= n)
        throw "indice hors limites";
    return tab[i*n + j];
}

Matrix Matrix::operator-() const{
    Matrix r(m, n);
    for(int k = 0; k < m*n; k++)
        r.tab[k] = -tab[k];
    return r;
}

bool Matrix::isSquare() const{
    return m == n;
}

Matrix Matrix::transpose() const{
    Matrix r(n, m);
    for(int i = 0; i < m; i++)
        for(int j = 0; j < n; j++)
            r.tab[j*m + i] = tab[i*n + j];
    return r;
}

std::ostream& operator<<(std::ostream& os, const Matrix& a){
    os << "[";
    for(int i = 0; i < a.m; i++){
        if(i > 0)
            os << ", ";
        os << "[";
        for(int j = 0; j < a.n; j++){
            if(j > 0)
                os << ", ";
            os << a.tab[i*a.n + j];
        }
        os << "]";
    }
    os << "]";
    return os;
}

std::istream& operator>>(std::istream& is, Matrix& a){
    int m, n;
    is >> m >> n;
    Matrix tmp(m, n);
    for(int k = 0; k < m*n; k++)
        is >> tmp.tab[k];
    a = tmp;
    return is;
}

Matrix operator+(const Matrix& a, const Matrix& b){
    if(a.getM() != b.getM() || a.getN() != b.getN())
        throw "tailles incompatibles";
    Matrix r(a.getM(), a.getN());
    for(int i = 0; i < a.getM(); i++)
        for(int j = 0; j < a.getN(); j++)
            r(i, j) = a(i, j) + b(i, j);
    return r;
}

Matrix operator-(const Matrix& a, const Matrix& b){
    if(a.getM() != b.getM() || a.getN() != b.getN())
        throw "tailles incompatibles";
    Matrix r(a.getM(), a.getN());
    for(int i = 0; i < a.getM(); i++)
        for(int j = 0; j < a.getN(); j++)
            r(i, j) = a(i, j) - b(i, j);
    return r;
}

Matrix operator*(const Matrix& a, const Matrix& b){
    if(a.getN() != b.getM())
        throw "tailles incompatibles";
    Matrix r(a.getM(), b.getN());
    for(int i = 0; i < a.getM(); i++)
        for(int j = 0; j < b.getN(); j++)
            for(int k = 0; k < a.getN(); k++)
                r(i, j) += a(i, k)*b(k, j);
    return r;
}

Matrix identity(int n){
    Matrix r(n, n);
    for(int i = 0; i < n; i++)
        r(i, i) = 1;
    return r;
}
