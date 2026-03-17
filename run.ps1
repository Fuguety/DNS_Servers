param(
     [Parameter(Mandatory = $true)]
     [string]$Mode,

     [string]$Domain
)

if (!(Test-Path "out"))
{
     New-Item -ItemType Directory -Path "out" | Out-Null
}

javac -d out src\*.java

if ($LASTEXITCODE -ne 0)
{
     exit 1
}

switch ($Mode.ToLower())
{
     "s1"
     {
          java -cp out MainServer
     }

     "s2"
     {
          java -cp out SecondaryDnsServer S2 5001 data/s2.csv
     }

     "s3"
     {
          java -cp out SecondaryDnsServer S3 5002 data/s3.csv
     }

     "s4"
     {
          java -cp out SecondaryDnsServer S4 5003 data/s4.csv
     }

     "client"
     {
          if ([string]::IsNullOrWhiteSpace($Domain))
          {
               Write-Host "Use: .\run.ps1 client example.com"
               exit 1
          }

          java -cp out Client $Domain
     }

     default
     {
          Write-Host "Use one of: s1, s2, s3, s4, client"
          exit 1
     }
}
