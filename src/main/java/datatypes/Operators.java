package datatypes;
public class Operators {
    /*Operators for matrix*/
    public Matrix multiplyMatrixByX (Matrix M, double x)
    {
        Matrix res = new Matrix(M.rowEff, M.colEff);

        for (int i = 0; i < M.rowEff ; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                res.matrix[i][j] = M.matrix[i][j] * x;
            }
        }

        return res;
    }

    public Matrix multiplyMatrix (Matrix M1, Matrix M2)
    {
        Matrix res = new Matrix(M1.rowEff, M2.colEff);

        for (int i = 0; i < M1.rowEff ; i++)
        {
            for (int j = 0; j < M2.colEff; j++)
            {
                for (int k = 0; k < M1.colEff; k++)
                {
                    res.matrix[i][j] = res.matrix[i][j] + (M1.matrix[i][k] * M2.matrix[k][j]);
                }
            }
        }

        return res;
    }

    public Matrix transposeMatrix (Matrix M)
    {
        Matrix res = new Matrix(M.colEff, M.rowEff);

        for (int i = 0; i < M.rowEff ; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                res.matrix[j][i] = M.matrix[i][j];
            }
        }

        return res;
    }

    public Matrix copyMatrix(Matrix M)
    {
        Matrix res = new Matrix(M.rowEff, M.colEff);

        for (int i = 0; i < M.rowEff ; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                res.matrix[i][j] = M.matrix[i][j];
            }
        }

        return res;
    }

    public Matrix makeIdentityMatrix(int n)
    {
        Matrix identity = new Matrix(n, n);
        for (int i = 0; i < n; i++)
        {
            for (int j = 0; j < n; j++)
            {
                if(i == j){
                    identity.matrix[i][j] = 1;
                }
                else{
                    identity.matrix[i][j] = 0;
                }
            }
        }
        return identity;
    }

    public Matrix removeLastColumn (Matrix M)
    {
        //Menghapus kolom terakhir dari sebuah matriks
        int m = M.rowEff;
        int n = M.colEff;
        Matrix res = new Matrix(m, n-1);
        for (int i = 0; i < m; i++)
        {
            for (int j = 0; j < n-1; j++)
            {
                res.matrix[i][j] = M.matrix[i][j];
            }
        }
        return res;
    }

    public Matrix getLastColumn (Matrix M)
    {
        //Menghasilkan kolom terakhir dari sebuah matriks
        Matrix res = new Matrix(M.rowEff, 1);
        for (int i = 0; i < M.rowEff; i++)
        {
            res.matrix[i][0] = M.matrix[i][M.colEff-1];
        }
        return res;
    }

    public Matrix mergeColumn (Matrix M1, Matrix M2)
    {
        // Menggabungkan 2 matriks menjadi 1 matriks augmented
        int m = M1.rowEff;
        int n1 = M1.colEff;
        int n2 = M2.colEff;
        Matrix res = new Matrix(m, n1 + n2);

        for (int i = 0; i < m; i++)
        {
            for (int j = 0; j < n1; j++)
            {
                res.matrix[i][j] = M1.matrix[i][j];
            }

            for (int k = 0; k < n2; k++)
            {
                res.matrix[i][k + n1] = M2.matrix[i][k];
            }
        }
        return res;
    }

    public void errorRounding(Matrix M)
    {
        for (int i = 0; i < M.rowEff; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                if (M.matrix[i][j] > 0.99999999999 && M.matrix[i][j] < 1.00000000001)
                {
                    M.matrix[i][j] = 1;
                }
                else if (M.matrix[i][j] > -0.00000000001 && M.matrix[i][j] < 0.00000000001)
                {
                    M.matrix[i][j] = 0;
                }
            }
        }
    }
}
